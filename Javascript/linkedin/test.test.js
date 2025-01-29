const assert = require("assert");
const { LinkedInApp } = require("./linked"); // Assuming the LinkedIn app is in main.js

describe("LinkedInApp", () => {
    test("Login first, then register, create profile, and verify profile display", () => {
      const app = new LinkedInApp();
  
      const mockInputs = [
        "testuser",           // Login username (before registration)
        "testpassword",       // Login password (before registration)
        "testuser",           // Register username
        "testuser@example.com", // Register email
        "Test@1234",          // Register password
        "job",                // Profile: status
        "Software Engineer",  // Profile: tagline
        "Yes",                // Add description?
        "Experienced software developer.", // Profile: description
        "Yes",                // Add experience?
        "CompanyA",           // Experience: company
        "Frontend Developer", // Experience: job description
        "Remote",             // Experience: mode
        "2020-01-01",         // Experience: join date
        "2022-01-01",         // Experience: end date
        "No",                 // Add more experiences?
        "Yes",                // Add education?
        "UniversityA",        // Education: school
        "B.Tech",             // Education: class
        "80%",                // Education: percentage
        "2016",               // Education: year from
        "2020",               // Education: year to
        "No",                 // Add more education?
        "Yes",                // Add skills?
        "JavaScript, React, Node.js", // Profile: skills
        "Yes",                // Confirm profile details
        "yes"                 // View profile for display
      ];
  
      let inputIndex = 0;
      const mockPrompt = () => mockInputs[inputIndex++];
  
      app.prompt = mockPrompt;
  
      // Attempt to login before registration
      app.login();
      expect(app.currentUser).toBeNull();
  
      // Register new user
      app.register();
      expect(app.users.length).toBe(1);
  
      // Login after registration
      app.login();
      expect(app.currentUser.username).toBe("testuser");
  
      // Create and confirm the profile
      app.viewProfile();
      expect(app.currentUser.profile.tagline).toBe("Software Engineer");
      expect(app.currentUser.profile.description).toBe("Experienced software developer.");
      expect(app.currentUser.profile.skills).toEqual(["JavaScript", "React", "Node.js"]);
      expect(app.currentUser.profile.experience).toHaveLength(1);
      expect(app.currentUser.profile.education).toHaveLength(1);
  
      // Verify profile display
      const displaySpy = jest.spyOn(console, "log");
      app.viewProfile();
      expect(displaySpy).toHaveBeenCalledWith(expect.stringContaining("Software Engineer"));
      expect(displaySpy).toHaveBeenCalledWith(expect.stringContaining("Experienced software developer."));
      expect(displaySpy).toHaveBeenCalledWith(expect.stringContaining("JavaScript, React, Node.js"));
      displaySpy.mockRestore();
    });
  });
    