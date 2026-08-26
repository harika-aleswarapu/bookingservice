package com.demo.bookingservice.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.demo.bookingservice.dto.BookingAcceptDto;
import com.demo.bookingservice.dto.ContinueBookingDto;
import com.demo.bookingservice.dto.ResponseStructure;
import com.demo.bookingservice.entity.Booking;
import com.demo.bookingservice.service.BookingService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@RestController
public class BookingController {

    @Autowired
    private BookingService bookingService;


    // =========================================================
    // CONTINUE BOOKING
    // =========================================================

    @PostMapping("/continuebooking")
    public ResponseStructure<Booking> continueBooking(
            @RequestParam("custid") int customerId,
            @RequestBody ContinueBookingDto dto) {

        return bookingService.continueBookingDto(
                customerId,
                dto
        );
    }


    // =========================================================
    // ASSIGN / ACCEPT RIDER
    // =========================================================

    @PostMapping("/booking/updateBooking/assignrider")
    public ResponseStructure<Booking> assignRider(
            @RequestBody BookingAcceptDto dto) {

        return bookingService.acceptRide(dto);
    }


    // =========================================================
    // NAVIGATE TO PICKUP
    // =========================================================

    @PostMapping("/navigatetopickup")
    public String navigateToPickup(
            @RequestParam("bookingid") int bookingid,
            HttpServletRequest request,
            HttpServletResponse response) {

        return bookingService.navigateToPickup(
                bookingid,
                request,
                response
        );
    }
    
    @PostMapping("/booking/rider/arrived")
    public void riderArrived(
            @RequestParam("bookingid") int bookingid) {

        bookingService.riderArrived(bookingid);
    }
    @PostMapping("/booking/rider/verifyotp")
    public String verifyOtp(
            @RequestParam("bookingid") int bookingid,
            @RequestParam("otp") int otp) {

        return bookingService.verifyOtp(bookingid, otp);
    }
    
    @PostMapping("/booking/rider/navigativedrop")
    public String navigateToDrop(
            @RequestParam("bookingid") int bookingid) {

        return bookingService.navigateToDrop(bookingid);
    }
    @PostMapping("/booking/rider/completedride")
    public String completedRide(
            @RequestParam("bookingid") int bookingid) {

        return bookingService.completedRide(bookingid);
    }
}