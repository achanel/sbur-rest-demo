package com.thehecklers.sburrestdemo.web;

import com.thehecklers.sburrestdemo.CoffeeRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Серверная страница из главы 7: Spring MVC + Thymeleaf.
 *
 * В отличие от REST-контроллера /coffees возвращает не JSON, а имя шаблона.
 * Список попадает в модель, шаблон coffees.html сам обновляет страницу
 * каждые 5 секунд.
 */
@Controller
class CoffeePageController {

    private final CoffeeRepository coffees;

    CoffeePageController(CoffeeRepository coffees) {
        this.coffees = coffees;
    }

    @GetMapping("/coffeepage")
    String getCoffees(Model model) {
        model.addAttribute("coffees", coffees.findAll());
        return "coffees";
    }
}
