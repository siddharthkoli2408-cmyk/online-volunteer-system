package com.volunteer.volunteer;

import com.volunteer.volunteer.entity.User;
import com.volunteer.volunteer.exception.ApiException;
import com.volunteer.volunteer.repository.UserRepository;
import com.volunteer.volunteer.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class VolunteerApplicationTests {

    @Autowired UserService userService;
    @Autowired UserRepository userRepository;

    @Test
    void contextLoadsAndAdminIsSeeded() {
        assertTrue(userRepository.existsByRole(User.ADMIN));
    }

    @Test
    void passwordsAreHashedAndLoginWorks() {
        User u = userService.register("Vol", "vol1@test.com", "123", "secret1", "", User.VOLUNTEER);
        assertNotEquals("secret1", u.getPassword());
        assertEquals(User.APPROVED, u.getStatus());
        assertEquals("vol1@test.com", userService.login("vol1@test.com", "secret1", User.VOLUNTEER).getEmail());
        assertThrows(ApiException.class, () -> userService.login("vol1@test.com", "wrong", User.VOLUNTEER));
    }

    @Test
    void coordinatorNeedsApprovalBeforeLogin() {
        User c = userService.register("Co", "co1@test.com", "123", "secret1", "", User.COORDINATOR);
        assertEquals(User.PENDING, c.getStatus());
        assertThrows(ApiException.class, () -> userService.login("co1@test.com", "secret1", User.COORDINATOR));
        userService.approve(c.getId());
        assertNotNull(userService.login("co1@test.com", "secret1", User.COORDINATOR));
    }

    @Test
    void cannotSelfRegisterAsAdminOrDuplicate() {
        assertThrows(ApiException.class,
                () -> userService.register("X", "x@test.com", "1", "secret1", "", User.ADMIN));
        userService.register("Dup", "dup@test.com", "1", "secret1", "", User.VOLUNTEER);
        assertThrows(ApiException.class,
                () -> userService.register("Dup", "dup@test.com", "1", "secret1", "", User.VOLUNTEER));
    }
}
