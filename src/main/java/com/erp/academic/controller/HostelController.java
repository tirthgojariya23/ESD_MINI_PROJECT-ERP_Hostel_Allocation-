
package com.erp.academic.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.erp.academic.service.HostelService;
import com.erp.academic.repository.StudentRepository;

@Controller
@RequestMapping("/rooms")
public class HostelController {

    private final HostelService hostelService;
    private final StudentRepository studentRepository;

    public HostelController(HostelService hostelService, StudentRepository studentRepository) {
        this.hostelService = hostelService;
        this.studentRepository = studentRepository;
    }

    @GetMapping("/")
    public String home() {
        return "redirect:/rooms";
    }

    // Display all rooms
    @GetMapping
    public String viewRooms(Model model) {
        model.addAttribute("rooms", hostelService.getAllRooms());
        model.addAttribute("students", studentRepository.findAll());
        return "rooms";
    }

    // Filter available rooms
    @GetMapping("/available")
    public String availableRooms(Model model) {
        model.addAttribute("rooms", hostelService.getAvailableRooms());
        model.addAttribute("students", studentRepository.findAll());
        return "rooms";
    }

    // Filter occupied rooms
    @GetMapping("/occupied")
    public String occupiedRooms(Model model) {
        model.addAttribute("rooms", hostelService.getOccupiedRooms());
        model.addAttribute("students", studentRepository.findAll());
        return "rooms";
    }

    // Filter rooms by floor
    @GetMapping("/floor")
    public String roomsByFloor(
            @RequestParam Integer floor,
            Model model) {
        model.addAttribute("rooms", hostelService.getRoomsByFloor(floor));
        model.addAttribute("students", studentRepository.findAll());
        return "rooms";
    }

    // Allocate room
    @PostMapping("/allocate")
    public String allocateRoom(
            @RequestParam Long roomId,
            @RequestParam Long studentId,
            RedirectAttributes redirectAttributes) {
        try {
            hostelService.allocateRoom(roomId, studentId);
            redirectAttributes.addFlashAttribute(
                    "success", "Room allocated successfully!");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/rooms";
    }

    // Modify allocation
    @PostMapping("/modify")
    public String modifyAllocation(
            @RequestParam Long roomId,
            @RequestParam Long studentId,
            RedirectAttributes redirectAttributes) {
        try {
            hostelService.modifyAllocation(roomId, studentId);
            redirectAttributes.addFlashAttribute(
                    "success", "Allocation modified successfully!");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/rooms";
    }

    // Vacate room
    @PostMapping("/vacate")
    public String vacateRoom(
            @RequestParam Long roomId,
            RedirectAttributes redirectAttributes) {
        try {
            hostelService.vacateRoom(roomId);
            redirectAttributes.addFlashAttribute(
                    "success", "Room vacated successfully!");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/rooms";
    }
}
