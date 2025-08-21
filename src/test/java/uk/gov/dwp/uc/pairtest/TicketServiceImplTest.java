package uk.gov.dwp.uc.pairtest;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import thirdparty.paymentgateway.TicketPaymentService;
import thirdparty.seatbooking.SeatReservationService;
import uk.gov.dwp.uc.pairtest.domain.TicketTypeRequest;
import uk.gov.dwp.uc.pairtest.exception.InvalidPurchaseException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TicketServiceImplTest {

    @Mock
    private TicketPaymentService paymentService;

    @Mock
    private SeatReservationService seatReservationService;

    @InjectMocks
    private TicketServiceImpl ticketService;

    private static final long VALID_ACCOUNT_ID = 1L;

    @BeforeEach
    void setup() {
        reset(paymentService, seatReservationService);
    }

    @Test
    void shouldPurchaseTicketsSuccessfully() {
        TicketTypeRequest adult = new TicketTypeRequest(TicketTypeRequest.Type.ADULT, 2);
        TicketTypeRequest child = new TicketTypeRequest(TicketTypeRequest.Type.CHILD, 1);
        TicketTypeRequest infant = new TicketTypeRequest(TicketTypeRequest.Type.INFANT, 1);

        ticketService.purchaseTickets(VALID_ACCOUNT_ID, adult, child, infant);

        verify(paymentService).makePayment(VALID_ACCOUNT_ID, 65);
        verify(seatReservationService).reserveSeat(VALID_ACCOUNT_ID, 3);
    }

    @Test
    void shouldThrowExceptionWhenAccountIdInvalid() {
        TicketTypeRequest adult = new TicketTypeRequest(TicketTypeRequest.Type.ADULT, 1);

        assertThrows(InvalidPurchaseException.class,
                () -> ticketService.purchaseTickets(0L, adult));
        verifyNoInteractions(paymentService, seatReservationService);
    }

    @Test
    void shouldThrowExceptionWhenNoTicketsProvided() {
        assertThrows(InvalidPurchaseException.class,
                () -> ticketService.purchaseTickets(VALID_ACCOUNT_ID));
        verifyNoInteractions(paymentService, seatReservationService);
    }

    @Test
    void shouldThrowExceptionWhenTicketLimitExceeded() {
        TicketTypeRequest adult = new TicketTypeRequest(TicketTypeRequest.Type.ADULT, 26);

        assertThrows(InvalidPurchaseException.class,
                () -> ticketService.purchaseTickets(VALID_ACCOUNT_ID, adult));
        verifyNoInteractions(paymentService, seatReservationService);
    }

    @Test
    void shouldThrowExceptionWhenNoAdultWithChildrenOrInfants() {
        TicketTypeRequest child = new TicketTypeRequest(TicketTypeRequest.Type.CHILD, 1);
        TicketTypeRequest infant = new TicketTypeRequest(TicketTypeRequest.Type.INFANT, 1);

        assertThrows(InvalidPurchaseException.class,
                () -> ticketService.purchaseTickets(VALID_ACCOUNT_ID, child, infant));
        verifyNoInteractions(paymentService, seatReservationService);
    }

    @Test
    void shouldAllowAdultOnly() {
        TicketTypeRequest adult = new TicketTypeRequest(TicketTypeRequest.Type.ADULT, 2);

        ticketService.purchaseTickets(VALID_ACCOUNT_ID, adult);

        verify(paymentService).makePayment(VALID_ACCOUNT_ID, 50);
        verify(seatReservationService).reserveSeat(VALID_ACCOUNT_ID, 2);
    }

    @Test
    void shouldAllowAdultWithOnlyInfant() {
        TicketTypeRequest adult = new TicketTypeRequest(TicketTypeRequest.Type.ADULT, 1);
        TicketTypeRequest infant = new TicketTypeRequest(TicketTypeRequest.Type.INFANT, 1);

        ticketService.purchaseTickets(VALID_ACCOUNT_ID, adult, infant);

        verify(paymentService).makePayment(VALID_ACCOUNT_ID, 25);
        verify(seatReservationService).reserveSeat(VALID_ACCOUNT_ID, 1);
    }

    @Test
    void shouldAllowMaxTicketsExactly25() {
        TicketTypeRequest adult = new TicketTypeRequest(TicketTypeRequest.Type.ADULT, 25);

        ticketService.purchaseTickets(VALID_ACCOUNT_ID, adult);

        verify(paymentService).makePayment(VALID_ACCOUNT_ID, 25 * 25);
        verify(seatReservationService).reserveSeat(VALID_ACCOUNT_ID, 25);
    }
}