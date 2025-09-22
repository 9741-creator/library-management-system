package library;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Scanner;

public class LIbrary {

	public static void main(String[] args) {
		 String url = "jdbc:postgresql://localhost:5432/user_management";
			String username="postgres";
			String password="root";
			 try (Connection con = DriverManager.getConnection(url, username, password);
		             Scanner sc = new Scanner(System.in)) {
				 Class.forName("org.postgresql.Driver");
			while(true) {
				System.out.println("\n------------library management------\n");
				System.out.println("1.add book");
				System.out.println("2.view all books");
				System.out.println("3.search book");
				System.out.println("4.update book");
				System.out.println("5.delete book");
				System.out.println("6.issue a book");
				System.out.println("7.return book");
				System.out.println("8.add multiple books");
				System.out.println("9.exit");
				System.out.println("enter the choice");
				int choice=sc.nextInt();
				switch(choice) {
				case 1:
					System.out.println("enter the book id");
					int id=sc.nextInt();
					System.out.println("enter the book name");
					String name=sc.next();
					System.out.println("enter the book author");
					String author=sc.next();
					System.out.println("enter the price");
					int price=sc.nextInt();
					String createUser="insert into BOOKS(BOOK_ID,BOOK_NAME,BOOK_AUTHOR,BOOK_PRICE)VALUES(?,?,?,?)";
					try(PreparedStatement ps=con.prepareStatement(createUser)){
						ps.setInt(1, id);
						ps.setString(2,name);
						ps.setString(3, author);
						ps.setInt(4,price);
						ps.executeUpdate();
						System.out.println("sudent addedd");
					}
					break;
				case 2:
					String fetchUser="select * from BOOKS";
					try(PreparedStatement ps=con.prepareStatement(fetchUser)){
						ResultSet res=ps.executeQuery();
						while(res.next()) {
							System.out.println(res.getInt("BOOK_ID") + "|" +
						res.getString("BOOK_NAME") + "|" + 
									res.getString("BOOK_AUTHOR") + "|" +
						res.getInt("BOOK_PRICE") + "|" );
						}
					}
					break;
				case 3:
					System.out.println("enter the book id");
					int id2=sc.nextInt();
					String searchUser="select * from BOOKS where BOOK_ID =?";
					try(PreparedStatement ps=con.prepareStatement(searchUser)){
						ps.setInt(1, id2);
						try(ResultSet res=ps.executeQuery()){
							if(res.next()) {
								System.out.println(res.getInt("BOOK_ID") + "|" +
										res.getString("BOOK_NAME") + "|" + 
													res.getString("BOOK_AUTHOR") + "|" +
										res.getInt("BOOK_PRICE") + "|" );
										}
									}
							}
					break;
				case 4:
					System.out.println("enter the book id to update");
					int id3=sc.nextInt();
					System.out.println("enter the price");
					int price3=sc.nextInt();
					String updateUser="update BOOKS set BOOK_NAME=? where BOOK_ID=?";
					try(PreparedStatement ps=con.prepareStatement(updateUser)){
						ps.setInt(1, id3);
						ps.setInt(2,price3);
		     	int rows=ps.executeUpdate();
		     	if(rows>0) {
		     		System.out.println("book update");
		     	}else {
		     		System.out.println("not update");
		     	}
					}
					break;
				case 5:
					System.out.println("enter the book id to delete");
					int id6=sc.nextInt();
				
					String deleteUser="delete from BOOKS where BOOK_ID=?";
					try(PreparedStatement ps=con.prepareStatement(deleteUser)){
						ps.setInt(1, id6);
					
						int rows=ps.executeUpdate();
						if(rows>0) {
							System.out.println("deleted");
						}else {
							System.out.println("not deleted");
						}
					}
					break;
				 case 6: // Issue Book (Transaction)
                     System.out.print("Enter Book ID to Issue: ");
                     int issueId = sc.nextInt();
                     try {
                         con.setAutoCommit(false);
                         String issueSQL = "UPDATE BOOKS SET AVAILABLE_COPIES = AVAILABLE_COPIES - 1 WHERE BOOK_ID=? AND AVAILABLE_COPIES > 0";
                         try (PreparedStatement ps = con.prepareStatement(issueSQL)) {
                             ps.setInt(1, issueId);
                             int rows = ps.executeUpdate();
                             if (rows > 0) {
                                 con.commit();
                                 System.out.println("Book issued successfully!");
                             } else {
                                 con.rollback();
                                 System.out.println("Book not available.");
                             }
                         }
                     } finally {
                         con.setAutoCommit(true);
                     }
                     break;
				  case 7: // Return Book (Transaction)
                      System.out.print("Enter Book ID to Return: ");
                      int returnId = sc.nextInt();
                      try {
                          con.setAutoCommit(false);
                          String returnSQL = "UPDATE BOOKS SET AVAILABLE_COPIES = AVAILABLE_COPIES + 1 WHERE BOOK_ID=?";
                          try (PreparedStatement ps = con.prepareStatement(returnSQL)) {
                              ps.setInt(1, returnId);
                              int rows = ps.executeUpdate();
                              if (rows > 0) {
                                  con.commit();
                                  System.out.println("Book returned successfully!");
                              } else {
                                  con.rollback();
                                  System.out.println("Book not found.");
                              }
                          }
                      } finally {
                          con.setAutoCommit(true);
                      }
                      break;
				   case 8: // Batch Insert
                       System.out.print("How many books to add? ");
                       int n = sc.nextInt();
                       sc.nextLine();
                       String batchSQL = "INSERT INTO BOOKS(TITLE, AUTHOR, PRICE, AVAILABLE_COPIES) VALUES (?, ?, ?, ?)";
                       try (PreparedStatement ps = con.prepareStatement(batchSQL)) {
                           for (int i = 0; i < n; i++) {
                               System.out.print("Enter Title: ");
                               String bt = sc.nextLine();
                               System.out.print("Enter Author: ");
                               String ba = sc.nextLine();
                               System.out.print("Enter Price: ");
                               double bp = sc.nextDouble();
                               System.out.print("Enter Copies: ");
                               int bc = sc.nextInt();
                               sc.nextLine(); // consume newline
                               ps.setString(1, bt);
                               ps.setString(2, ba);
                               ps.setDouble(3, bp);
                               ps.setInt(4, bc);
                               ps.addBatch();
                           }
                           ps.executeBatch();
                           System.out.println("Batch books added successfully!");
                       }
                       break;
               		case 9:
					System.out.println("exciting");
				return;
				default:
					System.out.println("invalid try again");
				}
			}
		}catch(Exception e) {
		   e.printStackTrace();
		}
	}
}