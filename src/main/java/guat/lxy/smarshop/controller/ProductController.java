package guat.lxy.smarshop.controller;

import com.github.pagehelper.PageInfo;
import guat.lxy.smarshop.entity.Product;
import guat.lxy.smarshop.service.CategoryService;
import guat.lxy.smarshop.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;

@Controller
@RequestMapping("/product")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;
    private final CategoryService categoryService;

    @GetMapping("/list")
    public String list(@RequestParam(defaultValue = "1") Integer pageNum,
                       @RequestParam(required = false) Integer categoryId,
                       @RequestParam(required = false) String name,
                       @RequestParam(required = false) BigDecimal minPrice,
                       @RequestParam(required = false) BigDecimal maxPrice,
                       Model model) {
        PageInfo<Product> pageInfo = productService.findPage(pageNum, 5, categoryId, name, minPrice, maxPrice);
        model.addAttribute("pageInfo", pageInfo);
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("categoryId", categoryId);
        model.addAttribute("name", name);
        model.addAttribute("minPrice", minPrice);
        model.addAttribute("maxPrice", maxPrice);
        return "product/list";
    }

    @PreAuthorize("hasAuthority('ROLE_admin')")
    @GetMapping("/add")
    public String addPage(Model model) {
        if (!model.containsAttribute("product")) {
            model.addAttribute("product", new Product());
        }
        model.addAttribute("categories", categoryService.findAll());
        return "product/form";
    }

    @PreAuthorize("hasAuthority('ROLE_admin')")
    @PostMapping("/add")
    public String add(@ModelAttribute Product product, RedirectAttributes redirectAttributes) {
        try {
            productService.add(product);
            redirectAttributes.addFlashAttribute("message", "商品添加成功");
            return "redirect:/product/list";
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
            redirectAttributes.addFlashAttribute("product", product);
            return "redirect:/product/add";
        }
    }

    @PreAuthorize("hasAuthority('ROLE_admin')")
    @GetMapping("/edit/{id}")
    public String editPage(@PathVariable Integer id, Model model) {
        if (!model.containsAttribute("product")) {
            model.addAttribute("product", productService.findById(id));
        }
        model.addAttribute("categories", categoryService.findAll());
        return "product/form";
    }

    @PreAuthorize("hasAuthority('ROLE_admin')")
    @PostMapping("/edit")
    public String edit(@ModelAttribute Product product, RedirectAttributes redirectAttributes) {
        try {
            productService.update(product);
            redirectAttributes.addFlashAttribute("message", "商品修改成功");
            return "redirect:/product/list";
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
            redirectAttributes.addFlashAttribute("product", product);
            return "redirect:/product/edit/" + product.getId();
        }
    }

    @PreAuthorize("hasAuthority('ROLE_admin')")
    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        productService.deleteById(id);
        redirectAttributes.addFlashAttribute("message", "商品删除成功");
        return "redirect:/product/list";
    }
}
