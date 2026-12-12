package com.demo.bookingservice.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.geo.Circle;
import org.springframework.data.geo.Distance;
import org.springframework.data.geo.GeoResult;
import org.springframework.data.geo.GeoResults;
import org.springframework.data.geo.Point;
import org.springframework.data.redis.connection.RedisGeoCommands;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.domain.geo.Metrics;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.demo.bookingservice.dto.BookingAcceptDto;
import com.demo.bookingservice.dto.BookingRequestDto;
import com.demo.bookingservice.dto.ContinueBookingDto;
import com.demo.bookingservice.dto.ResponseStructure;
import com.demo.bookingservice.entity.Booking;
import com.demo.bookingservice.exception.BookingNotFoundException;
import com.demo.bookingservice.repository.BookingRepository;
import com.demo.bookingservice.util.BookingStatus;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import tools.jackson.databind.ObjectMapper;

@Service
public class BookingService {

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private ObjectMapper objectMapper;


    // =========================================================
    // CONTINUE BOOKING
    // =========================================================

    public ResponseStructure<Booking> continueBookingDto(
            int customerId,
            ContinueBookingDto dto) {

        Booking booking = new Booking();

        booking.setCustomerId(customerId);

        booking.setPickupLatitude(
                dto.getPickupLatitude()
        );

        booking.setPickupLongitude(
                dto.getPickupLongitude()
        );

        booking.setPickupAddress(
                dto.getPickupAddress()
        );

        booking.setDropLatitude(
                dto.getDropLatitude()
        );

        booking.setDropLongitude(
                dto.getDropLongitude()
        );

        booking.setDropAddress(
                dto.getDropAddress()
        );

        booking.setDistance(
                dto.getDistance()
        );

        booking.setEstimatedTime(
                dto.getEstimatedTime()
        );


        // =====================================================
        // FARE
        // =====================================================

        double fare = 0;

        if (dto.getVehicleType()
                .equalsIgnoreCase("BIKE")) {

            fare = dto.getDistance() * 7 + 25;

        } else if (dto.getVehicleType()
                .equalsIgnoreCase("AUTO")) {

            fare = dto.getDistance() * 12 + 40;

        } else if (dto.getVehicleType()
                .equalsIgnoreCase("CAB")) {

            fare = dto.getDistance() * 18 + 80;

        } else {

            throw new RuntimeException(
                    "Invalid vehicle type"
            );
        }

        booking.setFare(fare);


        // =====================================================
        // OTP
        // =====================================================

        Random random = new Random();

        booking.setOtp(
                1000 + random.nextInt(9000)
        );


        // =====================================================
        // STATUS
        // =====================================================

        booking.setBookingStatus(
                BookingStatus.SEARCHING.name()
        );

        booking.setCreatedAt(
                LocalDateTime.now()
        );


        // =====================================================
        // SAVE BOOKING
        // =====================================================

        bookingRepository.save(booking);


        // =====================================================
        // SEARCH NEARBY RIDERS
        // =====================================================

        Point pickupPoint = new Point(
                dto.getPickupLongitude(),
                dto.getPickupLatitude()
        );

        GeoResults<RedisGeoCommands.GeoLocation<Object>> results =
                redisTemplate.opsForGeo().radius(
                        "RIDERCURRENTLOCATION",
                        new Circle(
                                pickupPoint,
                                new Distance(
                                        2,
                                        Metrics.KILOMETERS
                                )
                        )
                );

        List<String> shortlistedRiders =
                new ArrayList<>();


        if (results != null) {

            for (GeoResult<RedisGeoCommands.GeoLocation<Object>> result
                    : results) {

                String riderKey =
                        result.getContent()
                                .getName()
                                .toString();

                if (riderKey.endsWith(
                        dto.getVehicleType()
                                .toUpperCase())) {

                    shortlistedRiders.add(
                            riderKey
                    );
                }
            }
        }


        // =====================================================
        // SEND BOOKING TO RIDERS
        // =====================================================

        try {

            BookingRequestDto request =
                    new BookingRequestDto();

            request.setBookingId(
                    booking.getBookingId()
            );

            request.setPickupAddress(
                    booking.getPickupAddress()
            );

            request.setPickupLatitude(
                    booking.getPickupLatitude()
            );

            request.setPickupLongitude(
                    booking.getPickupLongitude()
            );

            request.setDropAddress(
                    booking.getDropAddress()
            );

            request.setDropLatitude(
                    booking.getDropLatitude()
            );

            request.setDropLongitude(
                    booking.getDropLongitude()
            );

            request.setTripDistance(
                    booking.getDistance()
            );

            request.setEstimatedTime(
                    booking.getEstimatedTime()
            );

            request.setFare(
                    booking.getFare()
            );

            request.setVehicleType(
                    dto.getVehicleType()
            );


            String bookingJson =
                    objectMapper.writeValueAsString(
                            request
                    );


            for (String riderKey :
                    shortlistedRiders) {

                String riderId =
                        riderKey.split("-")[0];

                redisTemplate
                        .opsForList()
                        .rightPush(
                                "RIDER_REQUEST:" + riderId,
                                bookingJson
                        );

                System.out.println(
                        "Booking sent to Rider : "
                                + riderId
                );
            }


            // =================================================
            // STORE BOOKING RIDERS
            // =================================================

            String bookingKey =
                    "BOOKING_RIDERS:"
                            + booking.getBookingId();

            for (String rider :
                    shortlistedRiders) {

                redisTemplate
                        .opsForSet()
                        .add(
                                bookingKey,
                                rider
                        );
            }

        } catch (Exception e) {

            e.printStackTrace();
        }


        // =====================================================
        // RESPONSE
        // =====================================================

        ResponseStructure<Booking> response =
                new ResponseStructure<>();

        response.setStatuscode(
                HttpStatus.CREATED.value()
        );

        response.setMessage(
                "Booking created successfully."
        );

        response.setData(booking);

        return response;
    }


    // =========================================================
    // ACCEPT RIDE
    // =========================================================

    public ResponseStructure<Booking> acceptRide(
            BookingAcceptDto dto) {

        Booking booking =
                bookingRepository
                        .findById(
                                dto.getBookingId()
                        )
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Booking not found"
                                )
                        );


        booking.setRiderId(
                dto.getRiderId()
        );

        booking.setBookingStatus(
                BookingStatus.RIDER_ACCEPTED.name()
        );

        booking.setAcceptedAt(
                LocalDateTime.now()
        );

        bookingRepository.save(booking);


        // =====================================================
        // GET RIDERS
        // =====================================================

        Set<Object> riders =
                redisTemplate
                        .opsForSet()
                        .members(
                                "BOOKING_RIDERS:"
                                        + dto.getBookingId()
                        );


        if (riders != null) {

            for (Object riderObj :
                    riders) {

                String riderKey =
                        riderObj.toString();

                String riderId =
                        riderKey.split("-")[0];


                // Don't remove accepted rider
                if (Long.parseLong(riderId)
                        == dto.getRiderId()) {

                    continue;
                }


                String riderRequestKey =
                        "RIDER_REQUEST:"
                                + riderId;

                List<Object> requests =
                        redisTemplate
                                .opsForList()
                                .range(
                                        riderRequestKey,
                                        0,
                                        -1
                                );


                if (requests != null) {

                    for (Object request :
                            requests) {

                        if (request.toString()
                                .contains(
                                        "\"bookingId\":"
                                                + dto.getBookingId()
                                )) {

                            redisTemplate
                                    .opsForList()
                                    .remove(
                                            riderRequestKey,
                                            1,
                                            request
                                    );
                        }
                    }
                }
            }
        }


        // =====================================================
        // DELETE TEMPORARY BOOKING RIDER SET
        // =====================================================

        redisTemplate.delete(
                "BOOKING_RIDERS:"
                        + dto.getBookingId()
        );


        // =====================================================
        // RESPONSE
        // =====================================================

        ResponseStructure<Booking> response =
                new ResponseStructure<>();

        response.setStatuscode(
                HttpStatus.OK.value()
        );

        response.setMessage(
                "Ride Accepted"
        );

        response.setData(booking);

        return response;
    }


    // =========================================================
    // NAVIGATE TO PICKUP
    // =========================================================

    public String navigateToPickup(
            int bookingid,
            HttpServletRequest request,
            HttpServletResponse response) {

        // =====================================================
        // FIND BOOKING
        // =====================================================

        Booking booking =
                bookingRepository
                        .findById((long) bookingid)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Booking not found"
                                )
                        );


        // =====================================================
        // UPDATE STATUS
        // =====================================================

        booking.setBookingStatus(
                BookingStatus.NAVIGATING_TO_PICKUP.name()
        );

        bookingRepository.save(booking);


        // =====================================================
        // GOOGLE MAPS URL
        // =====================================================

        String url =
                "https://www.google.com/maps/dir/?api=1"
                + "&destination="
                + booking.getPickupLatitude()
                + ","
                + booking.getPickupLongitude();


        System.out.println(
                "Google Maps URL: " + url
        );


        // =====================================================
        // RETURN URL
        // =====================================================

        return url;
    }
    public void riderArrived(int bookingid) {

        Booking booking = bookingRepository
                .findById((long) bookingid)
                .orElseThrow(() ->
                        new RuntimeException("Booking not found"));

        booking.setBookingStatus(
                BookingStatus.RIDER_ARRIVED.name()
        );

        bookingRepository.save(booking);
    }
    public String verifyOtp(int bookingid, int otp) {

        Booking booking = bookingRepository
                .findById((long) bookingid)
                .orElseThrow(() ->
                        new RuntimeException("Booking not found"));

        if (booking.getOtp() == otp) {

            booking.setBookingStatus(
                    BookingStatus.OTP_VERIFIED.name()
            );

            bookingRepository.save(booking);

            return "OTP Verified";
        }

        return "OTP Validation Failed";
    }
    public String navigateToDrop(int bookingid) {

        Booking b = bookingRepository
                .findById((long) bookingid)
                .orElseThrow(() ->
                        new RuntimeException("Booking not found"));

        b.setBookingStatus(
                BookingStatus.STARTED.name()
        );

        bookingRepository.save(b);

        return "Ride Started";
    }
    public String completedRide(int bookingid) {

        Booking b = bookingRepository
                .findById((long) bookingid)
                .orElseThrow(() ->
                        new BookingNotFoundException("Booking not found"));

        b.setBookingStatus(BookingStatus.COMPLETED.name());
        b.setCompletedAt(LocalDateTime.now());
        bookingRepository.save(b);

        // Notify RiderService so the rider becomes available again
        if (b.getRiderId() != null && b.getRiderId() > 0) {
            try {
                org.springframework.web.client.RestTemplate restTemplate =
                        new org.springframework.web.client.RestTemplate();
                String riderUrl = "http://localhost:8083/rider/completeride?riderid=" + b.getRiderId();
                restTemplate.postForObject(riderUrl, null, String.class);
            } catch (Exception e) {
                System.err.println("Warning: Could not notify RiderService: " + e.getMessage());
            }
        }

        // Booking status
        b.setBookingStatus(
                BookingStatus.COMPLETED.name()
        );

        // Completed time
        b.setCompletedAt(LocalDateTime.now());
        bookingRepository.save(b);

        // Rider Service
        // use b.getRiderId() to send riderId

        return "Ride Completed";
     }
}