package uk.gov.dwp.uc.pairtest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import thirdparty.paymentgateway.TicketPaymentService;
import thirdparty.seatbooking.SeatReservationService;
import uk.gov.dwp.uc.pairtest.domain.TicketTypeRequest;
import uk.gov.dwp.uc.pairtest.exception.InvalidPurchaseException;

import java.util.Arrays;
import java.util.Map;

public class TicketServiceImpl implements TicketService {

    private static final Logger log = LoggerFactory.getLogger(TicketServiceImpl.class);
    private static final int MAX_TICKETS = 25;
    private static final Map<TicketTypeRequest.Type, Integer> PRICE_MAP = Map.of(
            TicketTypeRequest.Type.ADULT, 25,
            TicketTypeRequest.Type.CHILD, 15,
            TicketTypeRequest.Type.INFANT, 0
    );

    private final TicketPaymentService paymentService;
    private final SeatReservationService seatReservationService;

    public TicketServiceImpl(TicketPaymentService paymentService,
                             SeatReservationService seatReservationService) {
        this.paymentService = paymentService;
        this.seatReservationService = seatReservationService;
    }

    /**
     * Should only have private methods other than the one below.
     */
    @Override
    public void purchaseTickets(Long accountId, TicketTypeRequest... ticketTypeRequests) throws InvalidPurchaseException {

        log.debug("Received ticket purchase request for accountId={} with {} requests",
                accountId, ticketTypeRequests != null ? ticketTypeRequests.length : 0);

        validateAccount(accountId);
        validateRequests(ticketTypeRequests);

        int numAdults = getTicketCount(ticketTypeRequests, TicketTypeRequest.Type.ADULT);
        int numChildren = getTicketCount(ticketTypeRequests, TicketTypeRequest.Type.CHILD);
        int numInfants = getTicketCount(ticketTypeRequests, TicketTypeRequest.Type.INFANT);

        int totalTickets = numAdults + numChildren + numInfants;

        validateTicketLimit(totalTickets);
        validateAdultRule(numAdults, numChildren, numInfants);

        int totalAmountToPay = calculateTotalAmount(ticketTypeRequests);
        int totalSeatsToReserve = numAdults + numChildren; // infants don’t need seats

        log.debug("AccountId={} | Adults={}, Children={}, Infants={}, TotalTickets={}, AmountToPay={}, SeatsToReserve={}",
                accountId, numAdults, numChildren, numInfants, totalTickets, totalAmountToPay, totalSeatsToReserve);

        paymentService.makePayment(accountId, totalAmountToPay);
        seatReservationService.reserveSeat(accountId, totalSeatsToReserve);

        log.debug("Ticket purchase completed successfully for accountId={}", accountId);
    }

    private void validateAccount(Long accountId) {
        if (accountId == null || accountId <= 0) {
            log.error("Invalid account ID: {}", accountId);
            throw new InvalidPurchaseException("Invalid account ID");
        }
    }

    private void validateRequests(TicketTypeRequest... ticketTypeRequests) {
        if (ticketTypeRequests == null || ticketTypeRequests.length == 0) {
            log.error("No ticket requests provided");
            throw new InvalidPurchaseException("No tickets requested");
        }
    }

    private void validateTicketLimit(int totalTickets) {
        if (totalTickets > MAX_TICKETS) {
            log.error("Ticket limit exceeded: requested={}, max={}", totalTickets, MAX_TICKETS);
            throw new InvalidPurchaseException("Cannot purchase more than 25 tickets at a time");
        }
    }

    private void validateAdultRule(int numAdults, int numChildren, int numInfants) {
        if (numAdults == 0 && (numChildren > 0 || numInfants > 0)) {
            log.error("Adult ticket required: children={}, infants={}", numChildren, numInfants);
            throw new InvalidPurchaseException("Child or Infant tickets require at least one Adult ticket");
        }
    }

    private int calculateTotalAmount(TicketTypeRequest... ticketTypeRequests) {
        return Arrays.stream(ticketTypeRequests)
                .mapToInt(req -> req.getNoOfTickets() * getTicketPrice(req.getTicketType()))
                .sum();
    }

    private int getTicketPrice(TicketTypeRequest.Type type) {
        Integer price = PRICE_MAP.get(type);
        if (price == null) {
            throw new InvalidPurchaseException("Unknown ticket type: " + type);
        }
        return price;
    }

    private int getTicketCount(TicketTypeRequest[] requests, TicketTypeRequest.Type type) {
        return Arrays.stream(requests)
                .filter(r -> r.getTicketType() == type)
                .mapToInt(TicketTypeRequest::getNoOfTickets)
                .sum();
    }
}