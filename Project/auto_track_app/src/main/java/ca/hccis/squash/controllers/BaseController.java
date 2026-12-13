/*
 * Project: Auto Track - Vehicle Cost & Maintenance Manager
 * Course: CIS-2232
 * Sprint: 5 - Project Review and Testing
 * File: BaseController.java
 * Author: Brian Lawt
 * Date: December 13, 2026
 *
 * Purpose:
 * Controls navigation to the Auto Track homepage
 * and about page. Stores the current date in the
 * user's HTTP session.
 *
 * Updated from the original BJM application template.
 */

package ca.hccis.squash.controllers;

import ca.hccis.squash.util.CisUtility;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Controller responsible for basic application navigation
 * and initializing the current date in the user's session.
 *
 * @author Brian Lawt
 */
@Controller
public class BaseController {

    /**
     * Displays the Auto Track homepage and stores
     * the current date in the user's HTTP session.
     *
     * @param session Current user's HTTP session
     * @return The application homepage template
     */
    @GetMapping("/")
    public String home(HttpSession session) {

        String currentDate =
                CisUtility.getCurrentDate("yyyy-MM-dd");

        session.setAttribute("currentDate", currentDate);

        return "index";
    }

    /**
     * Displays the Auto Track about page.
     *
     * @return The application about page template
     */
    @GetMapping("/about")
    public String about() {

        return "other/about";
    }
}