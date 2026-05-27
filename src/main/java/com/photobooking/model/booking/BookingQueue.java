package com.photobooking.model.booking;

import java.util.LinkedList;
import java.util.List;
import java.util.stream.Collectors;


public class BookingQueue {

    private LinkedList<Booking> bookingQueue;
    private BookingManager bookingManager;


    public BookingQueue(BookingManager bookingManager) {
        this.bookingQueue = new LinkedList<>();
        this.bookingManager = bookingManager;
    }

    //method to enqueue booking
    public boolean enqueue(Booking booking) {
        if (booking == null) {
            return false;
        }

        // Set booking status to PENDING by default
        booking.setStatus(Booking.BookingStatus.PENDING);

        // Add booking to the queue
        return bookingQueue.add(booking);
    }

    // method to remove
    public Booking dequeue() {
        if (bookingQueue.isEmpty()) {
            return null;
        }

        // Remove
        Booking booking = bookingQueue.removeFirst();

        // Save
        bookingManager.createBooking(booking);

        return booking;
    }

    //
    public Booking processBookingById(String bookingId) {
        if (bookingId == null || bookingQueue.isEmpty()) {
            return null;
        }

        // Find the booking with the given ID
        for (int i = 0; i < bookingQueue.size(); i++) {
            Booking booking = bookingQueue.get(i);
            if (booking.getBookingId().equals(bookingId)) {

                bookingQueue.remove(i);


                bookingManager.createBooking(booking);

                return booking;
            }
        }

        return null; // Booking not found
    }

    // peak function
    public Booking peek() {
        return bookingQueue.isEmpty() ? null : bookingQueue.getFirst();
    }

    //print elements of the queue
    public List<Booking> getAllQueuedBookings() {
        return new LinkedList<>(bookingQueue);
    }



// method to get a list of booking for desired photographer
    public List<Booking> getQueuedBookingsForPhotographer(String photographerId) {
        if (photographerId == null) {
            return new LinkedList<>();
        }

        return bookingQueue.stream()
                .filter(booking -> booking.getPhotographerId().equals(photographerId))
                .collect(Collectors.toList());
    }


    // method to get the total bookings from a client (Active )
    public List<Booking> getQueuedBookingsForClient(String clientId) {
        if (clientId == null) {
            return new LinkedList<>();
        }

        return bookingQueue.stream()
                .filter(booking -> booking.getClientId().equals(clientId))
                .collect(Collectors.toList());
    }

    public boolean isEmpty() {
        return bookingQueue.isEmpty();
    }

    public int size() {
        return bookingQueue.size();
    }


    // method ge the total number of bookings
    public int processAllBookings() {
        int processedCount = 0;

        while (!isEmpty()) {
            Booking booking = dequeue();
            if (booking != null) {
                processedCount++;
            }
        }

        return processedCount;
    }





}
