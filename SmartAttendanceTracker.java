import java.io.*;
import java.util.*;

class User{
    String role;
    String username;
    String password;

    User(String role,String username,String password){
        this.role=role;
        this.username=username;
        this.password=password;
    }
}

class Student{
    String name;
    String roll;
    String branch;
    int year;
    String section;

    Student(String name,String roll,String branch,int year,String section){
        this.name=name;
        this.roll=roll;
        this.branch=branch;
        this.year=year;
        this.section=section;
    }
}

class Attendance{
    String roll;
    String name;
    String status;
    String date;
    int hours;

    Attendance(String roll,String name,String status,String date,int hours){
        this.roll=roll;
        this.name=name;
        this.status=status;
        this.date=date;
        this.hours=hours;
    }
}

public class SmartAttendanceTracker{

    static Scanner sc=new Scanner(System.in);

    static ArrayList<User> users=new ArrayList<>();
    static ArrayList<Student> students=new ArrayList<>();
    static ArrayList<Attendance> attendance=new ArrayList<>();

    // HashMap for fast search
    static HashMap<String,Student> studentMap=new HashMap<>();


    static void register(){

        System.out.println("Role (Faculty/Student): ");
        String role=sc.next();

        System.out.println("Username: ");
        String username=sc.next();

        System.out.println("Password: ");
        String password=sc.next();

        if(password.length()<6){
            System.out.println("Password must be at least 6 characters");
            return;
        }

        users.add(new User(role,username,password));

        System.out.println("Registered Successfully");
    }


    static boolean login(){

        System.out.println("Role: ");
        String role=sc.next();

        System.out.println("Username: ");
        String username=sc.next();

        System.out.println("Password: ");
        String password=sc.next();

        for(User u:users){

            if(u.username.equals(username) && u.password.equals(password) && u.role.equals(role)){
                System.out.println("Login Successful");
                return true;
            }

        }

        System.out.println("Invalid Login");
        return false;
    }



    static void addStudent(){

        System.out.println("Student Name:");
        String name=sc.next();

        System.out.println("Roll:");
        String roll=sc.next();

        System.out.println("Branch:");
        String branch=sc.next();

        System.out.println("Year:");
        int year=sc.nextInt();

        System.out.println("Section:");
        String section=sc.next();

        for(Student s:students){

            if(s.roll.equals(roll) && s.section.equals(section)){
                System.out.println("Duplicate Roll Number");
                return;
            }

        }

        Student newStudent=new Student(name,roll,branch,year,section);

        students.add(newStudent);

        // add to hashmap
        studentMap.put(roll,newStudent);

        System.out.println("Student Added Successfully");

    }



    static void displayStudents(){

        System.out.println("Student List");

        for(Student s:students){

            System.out.println(s.name+" "+s.roll+" "+s.branch+" "+s.year+" "+s.section);

        }

    }



    static void deleteStudent(){

        System.out.println("Enter Roll Number:");
        String roll=sc.next();

        students.removeIf(s -> s.roll.equals(roll));

        // remove from hashmap
        studentMap.remove(roll);

        System.out.println("Student Deleted");

    }



    static void markAttendance(){

        System.out.println("Enter Date:");
        String date=sc.next();

        System.out.println("Hours:");
        int hours=sc.nextInt();

        for(Student s:students){

            System.out.println("Attendance for "+s.name+" (Present/Absent)");

            String status=sc.next();

            attendance.add(new Attendance(s.roll,s.name,status,date,hours));

        }

        System.out.println("Attendance Recorded");

    }



    static void sectionAnalysis(){

        System.out.println("Enter Year:");
        int year=sc.nextInt();

        System.out.println("Enter Section:");
        String section=sc.next();

        for(Student s:students){

            if(s.year==year && s.section.equals(section)){

                int total=0;
                int present=0;

                for(Attendance a:attendance){

                    if(a.roll.equals(s.roll)){
                        total++;
                        if(a.status.equalsIgnoreCase("Present")){
                            present++;
                        }
                    }

                }

                int percent=0;

                if(total>0){
                    percent=(present*100)/total;
                }

                System.out.println(s.roll+" "+s.name+" Attendance %: "+percent);

                if(percent<75){
                    System.out.println("Defaulter");
                }

            }

        }

    }



    static void reports(){

        int present=0;
        int absent=0;

        for(Attendance a:attendance){

            if(a.status.equalsIgnoreCase("Present")){
                present++;
            }else{
                absent++;
            }

        }

        System.out.println("Total Students: "+students.size());
        System.out.println("Present: "+present);
        System.out.println("Absent: "+absent);

    }



    static void myAttendance(){

        System.out.println("Enter Roll Number:");
        String roll=sc.next();

        int total=0;
        int present=0;

        for(Attendance a:attendance){

            if(a.roll.equals(roll)){

                total++;

                if(a.status.equalsIgnoreCase("Present")){
                    present++;
                }

                System.out.println(a.roll+" "+a.name+" "+a.date+" "+a.hours+" "+a.status);

            }

        }

        int percent=0;

        if(total>0){
            percent=(present*100)/total;
        }

        System.out.println("Attendance Percentage: "+percent+"%");

    }


    // HashMap Student Search
    static void searchStudent(){

        System.out.println("Enter Roll Number to Search:");
        String roll=sc.next();

        Student s=studentMap.get(roll);

        if(s==null){
            System.out.println("Student Not Found");
        }else{
            System.out.println("Student Found:");
            System.out.println(s.name+" "+s.roll+" "+s.branch+" "+s.year+" "+s.section);
        }

    }


    // Upload students from CSV
    static void uploadStudentsFromCSV(){

        try{

            System.out.println("Enter CSV File Path:");
            sc.nextLine();
            String path=sc.nextLine();

            BufferedReader br=new BufferedReader(new FileReader(path));

            String line;

            while((line=br.readLine())!=null){

                String[] data=line.split(",");

                String name=data[0];
                String roll=data[1];
                String branch=data[2];
                int year=Integer.parseInt(data[3]);
                String section=data[4];

                Student s=new Student(name,roll,branch,year,section);

                students.add(s);
                studentMap.put(roll,s);

            }

            br.close();

            System.out.println("Students Uploaded Successfully");

        }catch(Exception e){

            System.out.println("Error Reading File");

        }

    }


    // Export Attendance Report
    static void exportReport(){

        try{

            FileWriter fw=new FileWriter("attendance_report.csv");

            fw.write("Roll,Name,Date,Hours,Status\n");

            for(Attendance a:attendance){

                fw.write(a.roll+","+a.name+","+a.date+","+a.hours+","+a.status+"\n");

            }

            fw.close();

            System.out.println("Report Exported to attendance_report.csv");

        }catch(Exception e){

            System.out.println("Error Generating Report");

        }

    }



    public static void main(String[] args){

        while(true){

            System.out.println("\n1.Register");
            System.out.println("2.Login");
            System.out.println("3.Exit");

            int choice=sc.nextInt();

            switch(choice){

                case 1:
                    register();
                    break;

                case 2:

                    if(login()){

                        while(true){

                            System.out.println("\n1.Add Student");
                            System.out.println("2.Display Students");
                            System.out.println("3.Delete Student");
                            System.out.println("4.Mark Attendance");
                            System.out.println("5.Section Analysis");
                            System.out.println("6.Reports");
                            System.out.println("7.My Attendance");
                            System.out.println("8.Search Student");
                            System.out.println("9.Upload Students (CSV)");
                            System.out.println("10.Export Report");
                            System.out.println("11.Logout");

                            int ch=sc.nextInt();

                            switch(ch){

                                case 1: addStudent(); break;
                                case 2: displayStudents(); break;
                                case 3: deleteStudent(); break;
                                case 4: markAttendance(); break;
                                case 5: sectionAnalysis(); break;
                                case 6: reports(); break;
                                case 7: myAttendance(); break;
                                case 8: searchStudent(); break;
                                case 9: uploadStudentsFromCSV(); break;
                                case 10: exportReport(); break;
                                case 11: return;

                            }

                        }

                    }

                    break;

                case 3:
                    System.exit(0);

            }

        }

    }

}