package me.sectiontn.TP_SOA.service;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import me.sectiontn.TP_SOA.entity.StudentEntity;
import me.sectiontn.TP_SOA.repository.StudentRepository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {

    @Mock
    private StudentRepository repository;

    @InjectMocks
    private StudentService service;

    @Test
    void findAllReturnsEveryStudent() {
        List<StudentEntity> students = List.of(student(1L, "Amine", "L1"), student(2L, "Hassan", "L2"));
        given(repository.findAll()).willReturn(students);

        assertEquals(students, service.findAll());
    }

    @Test
    void findByIdReturnsTheStudent() {
        StudentEntity amine = student(1L, "Amine", "L1");
        given(repository.findById(1L)).willReturn(Optional.of(amine));

        assertSame(amine, service.findById(1L));
    }

    @Test
    void findByIdThrows404WhenMissing() {
        given(repository.findById(99L)).willReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> service.findById(99L));
        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
        assertEquals("Étudiant introuvable", ex.getReason());
    }

    @Test
    void createIgnoresTheIdSentByTheClient() {
        given(repository.save(any())).willAnswer(call -> call.getArgument(0));

        StudentEntity created = service.create(student(42L, "Mohamed", "L5"));

        assertNull(created.getId());
        assertEquals("Mohamed", created.getNom());
    }

    @Test
    void updateCopiesNameAndLevelOntoTheExistingStudent() {
        StudentEntity existing = student(5L, "Hassan", "L2");
        given(repository.findById(5L)).willReturn(Optional.of(existing));
        given(repository.save(existing)).willReturn(existing);

        StudentEntity updated = service.update(5L, student(77L, "Mohamed Ali", "M2"));

        assertEquals(5L, updated.getId());
        assertEquals("Mohamed Ali", updated.getNom());
        assertEquals("M2", updated.getLevel());
    }

    @Test
    void updateThrows404WhenMissing() {
        given(repository.findById(99L)).willReturn(Optional.empty());

        assertThrows(ResponseStatusException.class, () -> service.update(99L, student(null, "x", "y")));
        verify(repository, never()).save(any());
    }

    @Test
    void deleteRemovesTheStudent() {
        StudentEntity existing = student(5L, "Hassan", "L2");
        given(repository.findById(5L)).willReturn(Optional.of(existing));

        service.delete(5L);

        verify(repository).delete(existing);
    }

    @Test
    void deleteThrows404WhenMissing() {
        given(repository.findById(99L)).willReturn(Optional.empty());

        assertThrows(ResponseStatusException.class, () -> service.delete(99L));
        verify(repository, never()).delete(any());
    }

    private static StudentEntity student(Long id, String nom, String level) {
        StudentEntity student = new StudentEntity(nom, level);
        student.setId(id);
        return student;
    }
}
