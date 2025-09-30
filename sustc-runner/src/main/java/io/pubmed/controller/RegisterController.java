package io.pubmed.controller;

import io.pubmed.model.CostumerDetail;
import io.pubmed.service.CustomerDetailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/register")
public class RegisterController {

    @Autowired
    CustomerDetailService costumerDetailService;

    @GetMapping
    public String loginPage(Model model) {
        model.addAttribute("input", new CostumerDetail());
        return "register"; // This returns login.html
    }

    @PostMapping
    public String submitForm(@ModelAttribute CostumerDetail costumerDetail, Model model) {

        if (costumerDetailService.usernameAlreadyExist(costumerDetail)) {
            model.addAttribute("errorMessage", "Username Already Exist");
            return "register";
        }
        else {
            if (costumerDetailService.register(costumerDetail)) {
                return "redirect:/login";
            }
            else {
                model.addAttribute("errorMessage", "Register Failed");
                return "register";
            }
        }
    }

}
