import java.io.IOException;
import java.io.PrintWriter;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.DriverManager;
import java.sql.ResultSet;

@WebServlet("/handler/*")
public class server extends HttpServlet{
	public void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException, ServletException {
		Process(req, res);
	}
	public void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException, ServletException {
		Process(req, res);
	}

	public void Process(HttpServletRequest req, HttpServletResponse res) throws IOException, ServletException {

		String requestUrl = req.getRequestURI();

		res.setContentType("text/html");
		PrintWriter out = res.getWriter();

		
		if ( requestUrl.endsWith("updata") ) {
			String rno =  req.getParameter("rno");
			if ( studentExist(rno) ) {
				dbUpdate(req, out);
			} else {
				dbInsert(req, out);
			}
		} else if ( requestUrl.endsWith("cmd") ) {	
			String action = req.getParameter("action");
			String rno2 = req.getParameter("rno2");

			if ( action.equals("view") ) {
				this.dbView(rno2, out);
			} else if ( action.equals("delete") && !rno2.isEmpty() ) {
				this.dbDelete(rno2, out);
			} else {
				out.println("<h1>Roll no is not specified or command not found</h1>");
			}

		} else {
			out.println("<h1> No handler found </h1>");
		}
		out.close();
	}

	void dbView(String rno2, PrintWriter out) {
		try {
			Connection con = this.dbConnection();

			PreparedStatement pstmt;
			if ( !rno2.isEmpty() ) {
				pstmt = con.prepareStatement("SELECT * FROM students WHERE rno=?");
			} else {
				pstmt = con.prepareStatement("SELECT * FROM students WHERE rno>?");
				rno2 = "0";
			}

			pstmt.setInt(1, Integer.valueOf(rno2));
			ResultSet rs = pstmt.executeQuery();
			
			if ( !rs.isBeforeFirst() ) {
				out.println("<h1> Roll no "+rno2+" dosen't exist</h1>");
				pstmt.close();
				con.close();
				return;
			}

			out.println("<html>");
			out.println("<body>");
			out.println("<table>");

			out.println("<tr>");
			out.println("<th>Sr.No</th>");
			out.println("<th>Course</th>");
			out.println("<th>Name</th>");
			out.println("<th>Roll No.</th>");
			out.println("<th>Semester</th>");
			out.println("<th>Gender</th>");
			out.println("</tr>");
			
			while (rs.next()) {
				String sno = rs.getString("sno");
				String course = rs.getString("course");
				String name = rs.getString("name");
				String rno = rs.getString("rno");
				String sem = rs.getString("sem");
				String gen = rs.getString("gen");

				out.println("<tr>");
				out.println("<td>"+sno+"</td>");
				out.println("<td>"+course+"</td>");
				out.println("<td>"+name+"</td>");
				out.println("<td>"+rno+"</td>");
				out.println("<td>"+sem+"</td>");
				out.println("<td>"+gen+"</td>");
				out.println("</tr>");
			}
			out.println("</table>");
			out.println("</body>");
			out.println("</html>");

			out.println("<h1>Data Fetched Successfully</h1>");
			pstmt.close();
			con.close();
		} catch (Exception e) {
			out.println("<h2>Unexpected Error: "+e.getMessage()+" </h2>");
		}
	}

	void dbDelete(String rno2, PrintWriter out) {
		try {
			Connection con = this.dbConnection();
			
			PreparedStatement pstmt = con.prepareStatement("DELETE FROM students WHERE rno=?");
			pstmt.setInt(1, Integer.valueOf(rno2));
			int result = pstmt.executeUpdate();
				
			if ( result == 0 ) {
				out.println("<h1> Roll no "+rno2+" dosen't exist</h1>");
				pstmt.close();
				con.close();
				return;
			}

			out.println("<h1>Data Deleted Successfully</h1>");
			pstmt.close();
			con.close();
		} catch (Exception e) {
			out.println("<h2>Unexpected Error: "+e.getMessage()+" </h2>");
		}
	}
	

	void dbInsert(HttpServletRequest req, PrintWriter out) {
		String sno = req.getParameter("sno");
		String course = req.getParameter("course");
		String name = req.getParameter("name");
		String rno =  req.getParameter("rno");
		String sem = req.getParameter("sem");
		String gen = req.getParameter("gen");

		if ( sno.isEmpty() ) {
			int sno2 = getLen();
			if (sno2 < 0) {
				out.println("<h2>Enter sr. no ( can't get automatically) </h2>");
				out.close();
				return;
			} else {
				sno2++;
			}
			sno = String.valueOf(sno2);
		}

		try {
			Connection con = this.dbConnection();
			PreparedStatement pstmt = con.prepareStatement("INSERT INTO STUDENTS VALUES ( ?, ?, ?, ?, ?, ?)");

			pstmt.setInt(1, Integer.valueOf(sno));
			pstmt.setString(2, course);
			pstmt.setString(3, name);
			pstmt.setInt(4, Integer.valueOf(rno));
			pstmt.setString(5, sem);
			pstmt.setString(6, gen);
			pstmt.executeUpdate();
			
			out.println("<h1>Data Submitted Successfully</h1>");
			pstmt.close();
			con.close();
		} catch (Exception e) {
			out.println("<h2>Unexpected Error: "+e.getMessage()+" </h2>");
		}
	}

	boolean studentExist(String rno) {
		try {
			Connection con = this.dbConnection();
			PreparedStatement pstmt = con.prepareStatement("SELECT * FROM STUDENTS WHERE rno=?");

			pstmt.setInt(1, Integer.valueOf(rno));
			ResultSet exist = pstmt.executeQuery();
			if (!exist.next()) {
				pstmt.close();
				con.close();
				return false;
			}
			pstmt.close();
			con.close();
			return true;
		} catch (Exception e) {
			return false;
		}
	}

	int getLen() {
		int len = 0;
		try {
			Connection con = this.dbConnection();
			PreparedStatement pstmt = con.prepareStatement("SELECT * FROM STUDENTS");
	
			ResultSet data = pstmt.executeQuery();
			while ( data.next() ) {
				len++;
			}
			pstmt.close();
			con.close();
			return len;
		} catch (Exception e) {
			return -1;
		}
	}
		

	void dbUpdate(HttpServletRequest req, PrintWriter out) {
		String sno = req.getParameter("sno");
		String course = req.getParameter("course");
		String name = req.getParameter("name");
		String rno =  req.getParameter("rno");
		String sem = req.getParameter("sem");
		String gen = req.getParameter("gen");

		try {
			Connection con = this.dbConnection();
			PreparedStatement pstmt = con.prepareStatement("UPDATE students SET course=?, name=?, sem=? WHERE rno=?");
			
			pstmt.setString(1, course);
			pstmt.setString(2, name);
			pstmt.setString(3, sem);
			pstmt.setInt(4, Integer.valueOf(rno));
			int result = pstmt.executeUpdate();
			if ( result == 0 ) {
				pstmt.close();
				con.close();
				return;
			}

			if ( !sno.isEmpty() ) {
				PreparedStatement q = con.prepareStatement("UPDATE students SET sno=? WHERE rno=?");
				q.setInt(1, Integer.valueOf(sno));
				q.setInt(2, Integer.valueOf(rno));
				q.executeUpdate();
			}
			if ( !gen.isEmpty() ) {
				PreparedStatement q = con.prepareStatement("UPDATE students SET gen=? WHERE rno=?");
				q.setString(1, gen);
				q.setInt(2, Integer.valueOf(rno));
				q.executeUpdate();
			}

			out.println("<h1>Data Updated Successfully</h1>");
			pstmt.close();
			con.close();
		} catch (Exception e) {
			out.println("<h2>Unexpected Error: "+e.getMessage()+" </h2>");
		}
	}


	Connection dbConnection() throws SQLException, ClassNotFoundException {
		String dbDriver = "org.mariadb.jdbc.Driver";
		String dbUrl = "jdbc:mariadb://localhost:3306/dbstudent";
		String user = "newuser";
		String password = "user123";

		Class.forName(dbDriver);
		Connection conn = DriverManager.getConnection(dbUrl, user, password);
		
		Statement stmt = conn.createStatement();
		String create_table = "CREATE TABLE IF NOT EXISTS students(" +
					"sno INT PRIMARY KEY," +
					"course VARCHAR(50) NOT NULL," +
					"name VARCHAR(20) NOT NULL," +
					"rno INT NOT NULL UNIQUE," +
					"sem VARCHAR(10) NOT NULL," +
					"gen VARCHAR(6)" +
				      ");";
		stmt.executeQuery(create_table);
		stmt.close();
		return conn;
	}
}


