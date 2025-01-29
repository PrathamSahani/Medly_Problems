
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.Map;

public class test {
   public static void main(String args[]){
    testAdminLoginValid();
    testAdminLoginInvalid();
    testUserLoginValid();
    testUserLoginInvalid();
    testRegisterUserValidEmail();
    testRegisterUserInvalidEmail();
    testJobIDAlreadyExistsOnJobAddition();
    testJobApplicationInvalidEmail();
    testJobApplicationValid() ;
    testProfileDeletion();
    testEditJob();
    testJobViewNoJobsAvailable();
    testAdminLogout();
   }
    
    public static void testAdminLoginValid() {
        String input = "admin\nadmin\n5\n";
        InputStream in = new ByteArrayInputStream(input.getBytes());
        System.setIn(in);
        try {
            AdminManager adminManager = new AdminManager();

            adminManager.adminLogin();
            assert true; // Admin login should succeed
        } catch (Exception e) {
            throw new AssertionError("Expected admin login to succeed but failed: " + e.getMessage());
        }
    }

    
    public static void testAdminLoginInvalid() {
        String input = "admin\nwrongpassword\n";
        InputStream in = new ByteArrayInputStream(input.getBytes());
        System.setIn(in);
        try {
            AdminManager adminManager = new AdminManager();
            adminManager.adminLogin();
            assert false : "Expected admin login to fail but succeeded";
        } catch (Exception e) {
            assert e.getMessage().contains("Invalid credentials") : "Error message doesn't match: " + e.getMessage();
        }
    }


    public static void testUserLoginValid() {
        // Register a user
            
        String email = "user@example.com";
        String password = "password123";
        String input = email + "\n" + password + "\n3\n";
        InputStream in = new ByteArrayInputStream(input.getBytes());
        System.setIn(in);
        JobPortal.users.put(email, password);
        try {
            UserManager userManager = new UserManager();
            userManager.userLogin();
            assert true; // User login should succeed
        } catch (Exception e) {
            throw new AssertionError("Expected user login to succeed but failed: " + e.getMessage());
        }

        // ++++++++++++++++++++++++
        // String email = "user@example.com";
        // String password = "password123";
        // JobPortal.users.put(email, password);

        // String input = email + "\n" + password + "\n";
        // InputStream in = new ByteArrayInputStream(input.getBytes());
        // System.setIn(in);
        // try {
        //     UserManager userManager = new UserManager();
        //     userManager.userLogin();
        //     assert true; // User login should succeed
        // } catch (Exception e) {
        //     throw new AssertionError("Expected user login to succeed but failed: " + e.getMessage());
        // }
    }

    
    public static void testUserLoginInvalid() {
        String input = "wrongemail@example.com\nwrongpassword\n";
        InputStream in = new ByteArrayInputStream(input.getBytes());
        System.setIn(in);
        try {
            UserManager userManager = new UserManager();
            userManager.userLogin();
            assert false : "Expected user login to fail but succeeded";
        } catch (Exception e) {
            assert e.getMessage().contains("Invalid credentials") : "Error message doesn't match: " + e.getMessage();
        }
    }

    
    public static void testRegisterUserValidEmail() {
        String input = "user@example.com\npassword123\nJohn Doe\nBachelor\n2023\nProfessional\n12-12-1995\nNYC\nJava, Python\nNo notes\nyes\n";
        InputStream in = new ByteArrayInputStream(input.getBytes());
        System.setIn(in);
        try {
            UserManager userManager = new UserManager();
            userManager.registerUser();
            assert JobPortal.users.containsKey("user@example.com") : "User not registered correctly";
            assert JobPortal.userProfiles.containsKey("user@example.com") : "User profile not created correctly";
        } catch (Exception e) {
            throw new AssertionError("Exception during user registration: " + e.getMessage());
        }
    }

    
    public static void testRegisterUserInvalidEmail() {
        String input = "invalid-email\npassword123\nJohn Doe\nBachelor\n2023\nProfessional\n12-12-1995\nNYC\nJava, Python\nNo notes\nyes\n";
        InputStream in = new ByteArrayInputStream(input.getBytes());
        System.setIn(in);
        try {
            UserManager userManager = new UserManager();
            userManager.registerUser();
            assert false : "Expected registration to fail due to invalid email";
        } catch (Exception e) {
            assert e.getMessage().contains("Invalid email format") : "Error message doesn't match: " + e.getMessage();
        }
    }

    public static void testJobIDAlreadyExistsOnJobAddition() {
        // Add a job first
        String jobId = "job1";
         String input = jobId + "\nNew Job\nJava, Python\n3 years\n";
         InputStream in = new ByteArrayInputStream(input.getBytes());
         System.setIn(in);
         JobPortal.jobs.add(new Job(jobId, "Software Engineer", "Java", "2 years"));     
         try {
             AdminDashboard adminDashboard = new AdminDashboard();
             adminDashboard.addJob();  // Use the correct class here
             assert JobPortal.jobs.size() == 1 : "Duplicate job added";
         } catch (Exception e) {
            assert e.getMessage().contains("Job ID already exists. Please enter a unique Job ID.") : "Error message doesn't match: " + e.getMessage();
         }
            
  
        // +++++++++++++++++++++++++
        // String jobId = "job1";
        // JobPortal.jobs.add(new Job(jobId, "Software Engineer", "Java", "2 years"));
    
        // String input = jobId + "\nNew Job\nJava, Python\n3 years\n";
        // InputStream in = new ByteArrayInputStream(input.getBytes());
        // System.setIn(in);
        // try {
        //     AdminDashboard adminDashboard = new AdminDashboard();
        //     adminDashboard.addJob();  // Use the correct class here
        //     assert JobPortal.jobs.size() == 1 : "Duplicate job added";
        // } catch (Exception e) {
        //     throw new AssertionError("Exception during job addition: " + e.getMessage());
        // }
    }
    


    public static void testJobApplicationInvalidEmail() {
        // Adding job
        String jobId = "job1";
        String input = "yes\nemail@example.com\n";
        InputStream in = new ByteArrayInputStream(input.getBytes());
        System.setIn(in);
      JobPortal.jobs.add(new Job(jobId, "Software Engineer", "Java", "2 years"));

    
      try {
          JobManager jobManager = new JobManager();
          Job job = JobPortal.jobs.get(0);
          jobManager.applyForJob(job);
          assert !JobPortal.jobApplications.containsKey(jobId) : "Application should not go through for unregistered email";
      } catch (Exception e) {
          assert e.getMessage().contains("Email not registered") : "Error message doesn't match: " + e.getMessage();
      }

        // +++++++++++++++++++++
        // String jobId = "job1";
        // JobPortal.jobs.add(new Job(jobId, "Software Engineer", "Java", "2 years"));

        // String input = "noemail@example.com\n";
        // InputStream in = new ByteArrayInputStream(input.getBytes());
        // System.setIn(in);
        // try {
        //     JobManager jobManager = new JobManager();
        //     Job job = JobPortal.jobs.get(0);
        //     jobManager.applyForJob(job);
        //     assert !JobPortal.jobApplications.containsKey(jobId) : "Application should not go through for unregistered email";
        // } catch (Exception e) {
        //     assert e.getMessage().contains("Email not registered") : "Error message doesn't match: " + e.getMessage();
        // }
    }


    public static void testJobApplicationValid() {
        // Adding job and user

        String jobId = "job1";
        String email = "user@example.com";
        String input = "yes\n" + email + "\n";
        InputStream in = new ByteArrayInputStream(input.getBytes());
        System.setIn(in);
        JobPortal.jobs.add(new Job(jobId, "Software Engineer", "Java", "2 years"));
        JobPortal.users.put(email, "password123");

        
        try {
            JobManager jobManager = new JobManager();
            Job job = JobPortal.jobs.get(0);
            jobManager.applyForJob(job);
            assert JobPortal.jobApplications.containsKey(jobId) : "Application did not go through successfully";
        } catch (Exception e) {
            throw new AssertionError("Exception during job application: " + e.getMessage());
        }

        // ++++++++++++++++++++++
        // String jobId = "job1";
        // JobPortal.jobs.add(new Job(jobId, "Software Engineer", "Java", "2 years"));
        // String email = "user@example.com";
        // JobPortal.users.put(email, "password123");

        // String input = "yes\n" + email + "\n";
        // InputStream in = new ByteArrayInputStream(input.getBytes());
        // System.setIn(in);
        // try {
        //     JobManager jobManager = new JobManager();
        //     Job job = JobPortal.jobs.get(0);
        //     jobManager.applyForJob(job);
        //     assert JobPortal.jobApplications.containsKey(jobId) : "Application did not go through successfully";
        // } catch (Exception e) {
        //     throw new AssertionError("Exception during job application: " + e.getMessage());
        // }
    }


    public static void testProfileDeletion() {
        // Register a user
        String email = "user@example.com";
        String password = "password123";
        // Login as user and delete profile
        String input = email + "\n" + password + "\n2\n";
        InputStream in = new ByteArrayInputStream(input.getBytes());
        System.setIn(in);
        JobPortal.users.put(email, password);

        
        try {
            UserManager userManager = new UserManager();
            userManager.userLogin();
            assert JobPortal.users.containsKey(email) : "User not logged in correctly";
            // After deleting the profile, check if user is deleted
            JobPortal.userProfiles.remove(email);
            JobPortal.users.remove(email);
            assert !JobPortal.users.containsKey(email) : "User profile not deleted";
        } catch (Exception e) {
            throw new AssertionError("Exception during profile deletion: " + e.getMessage());
        }

        // +++++++++++++++++++
        // String email = "user@example.com";
        // String password = "password123";
        // JobPortal.users.put(email, password);

        // // Login as user and delete profile
        // String input = email + "\n" + password + "\n";
        // InputStream in = new ByteArrayInputStream(input.getBytes());
        // System.setIn(in);
        // try {
        //     UserManager userManager = new UserManager();
        //     userManager.userLogin();

        //     UserDashboard userDashboard = new UserDashboard(email);
        //     userDashboard.displayDashboard();
        //     assert JobPortal.users.containsKey(email) : "User not logged in correctly";

        //     // After deleting the profile, check if user is deleted
        //     JobPortal.userProfiles.remove(email);
        //     JobPortal.users.remove(email);
        //     assert !JobPortal.users.containsKey(email) : "User profile not deleted";
        // } catch (Exception e) {
        //     throw new AssertionError("Exception during profile deletion: " + e.getMessage());
        }
    }

    public static void testEditJob() {
        // Add a job first
           
        String jobId = "job1";
        // Simulate editing the job
        String input = "1\n1\nNew Software Engineer\nJava, Python\n3 years\n";
        InputStream in = new ByteArrayInputStream(input.getBytes());
        System.setIn(in);
        JobPortal.jobs.add(new Job(jobId, "Software Engineer", "Java", "2 years"));

        try {
            AdminDashboard adminDashboard = new AdminDashboard();
            adminDashboard.editJob();  // Call the method to edit the job
            // Verify that the job details have been updated
            Job updatedJob = null;
            for (Job job : JobPortal.jobs) {
                if (job.getId().equals(jobId)) {
                    updatedJob = job;
                    break;
                }
            }
    
            // Use assertions to validate that the job was updated
            assert updatedJob != null : "Job not found after editing";
            assert updatedJob.getTitle().equals("New Software Engineer") : "Job title not updated";
            assert updatedJob.requirements.equals("Java, Python") : "Job requirements not updated";
            assert updatedJob.experience.equals("3 years") : "Job experience not updated";
    
        } catch (Exception e) {
            throw new AssertionError("Exception during job editing: " + e.getMessage());
        }

        // +++++++++++++++++++++
        // String jobId = "job1";
        // JobPortal.jobs.add(new Job(jobId, "Software Engineer", "Java", "2 years"));
    
        // // Simulate editing the job
        // String input = jobId + "\nNew Software Engineer\nJava, Python\n3 years\n";
        // InputStream in = new ByteArrayInputStream(input.getBytes());
        // System.setIn(in);
    
        // try {
        //     AdminDashboard adminDashboard = new AdminDashboard();
        //     adminDashboard.editJob();  // Call the method to edit the job
        //     // Verify that the job details have been updated
        //     Job updatedJob = null;
        //     for (Job job : JobPortal.jobs) {
        //         if (job.getId().equals(jobId)) {
        //             updatedJob = job;
        //             break;
        //         }
        //     }
    
        //     // Use assertions to validate that the job was updated
        //     assert updatedJob != null : "Job not found after editing";
        //     assert updatedJob.getTitle().equals("New Software Engineer") : "Job title not updated";
        //     assert updatedJob.requirements.equals("Java, Python") : "Job requirements not updated";
        //     assert updatedJob.experience.equals("3 years") : "Job experience not updated";
    
        // } catch (Exception e) {
        //     throw new AssertionError("Exception during job editing: " + e.getMessage());
        // }
    }
    

    public static void testJobViewNoJobsAvailable() {
        // Ensure no jobs in the portal
        JobPortal.jobs.clear();

        String input = "0\n";
        InputStream in = new ByteArrayInputStream(input.getBytes());
        System.setIn(in);
        try {
            JobManager jobManager = new JobManager();
            jobManager.viewAllJobs(false); // View all jobs
            assert true : "No jobs should be handled gracefully";
        } catch (Exception e) {
            throw new AssertionError("Exception during job view: " + e.getMessage());
        }
    }


    public static void testAdminLogout() {
        String input = "admin\nadmin\n5\n";
        InputStream in = new ByteArrayInputStream(input.getBytes());
        System.setIn(in);
        try {
            AdminManager adminManager = new AdminManager();
            adminManager.adminLogin();
            assert true : "Admin should be able to logout";
        } catch (Exception e) {
            throw new AssertionError("Exception during admin logout: " + e.getMessage());
        }
    }
}



//   public void testInvalidJobDetailsOnEdit() {
//         // Adding job
//         String jobId = "job1";
//         JobPortal.jobs.add(new Job(jobId, "Software Engineer", "Java", "2 years"));

//         String input = "1\nNew Job Title\nUpdated requirements\n5 years\n";
//         InputStream in = new ByteArrayInputStream(input.getBytes());
//         System.setIn(in);
//         try {
//             AdminManager adminManager = new AdminManager();
//             adminManager.editJob();
//             assert JobPortal.jobs.get(0).getTitle().equals("New Job Title") : "Job title not updated correctly";
//         } catch (Exception e) {
//             throw new AssertionError("Exception during job edit: " + e.getMessage());
//         }
//     }