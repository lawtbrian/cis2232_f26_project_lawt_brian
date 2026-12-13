/**
 * Author: Brian Lawt
 * Date: December 12, 2026
 * Class: CIS2232
 * Description: Handles navigation to the Auto Track reports page.
 */

package ca.hccis.squash.controllers;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Controller responsible for displaying the Auto Track reports menu.
 *
 * @author Brian Lawt
 * @since 2026-12-12
 */
@Controller
@RequestMapping("/report")
public class ReportController {

    private static final Logger logger =
            LoggerFactory.getLogger(ReportController.class);

    /**
     * Displays the list of available Auto Track vehicle reports.
     *
     * @return The vehicle reports menu template
     */
    @GetMapping("")
    public String home() {

        logger.info("Displaying the Auto Track reports menu");

        return "report/list";
    }
}