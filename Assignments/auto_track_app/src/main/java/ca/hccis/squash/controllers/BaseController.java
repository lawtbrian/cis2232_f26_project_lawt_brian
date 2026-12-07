package ca.hccis.squash.controllers;

import ca.hccis.squash.util.CisUtility;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Project: Auto Track - Vehicle Cost & Maintenance Manager
 * Course: CIS-2232
 * File: BaseController.java
 * Author: Brian Lawt
 * Date: December 3, 2026
 *
 * Purpose:
 * Controls navigation to the homepage and about page.
 * Updated from the original BJM application template.
 */
@Controller
public class BaseController {

    /**
     * Displays the Auto Track homepage.
     */
    @RequestMapping("/")
    public String home(HttpSession session) {

        String currentDate =
                CisUtility.getCurrentDate("yyyy-MM-dd");

        session.setAttribute("currentDate", currentDate);

        return "index";
    }

    /**
     * Displays the about page.
     */
    @RequestMapping("/about")
    public String about() {
        return "other/about";
    }
}