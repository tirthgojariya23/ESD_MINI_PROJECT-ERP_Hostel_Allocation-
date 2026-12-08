
package com.erp.academic.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.erp.academic.entity.Hostel;
import com.erp.academic.entity.Student;
import com.erp.academic.repository.HostelRepository;
import com.erp.academic.repository.StudentRepository;

@Service
public class HostelService {

    private final HostelRepository hostelRepository;
    private final StudentRepository studentRepository;

    public HostelService(
            HostelRepository hostelRepository,
            StudentRepository studentRepository) {
        this.hostelRepository = hostelRepository;
        this.studentRepository = studentRepository;
    }

    // Display all rooms
    public List<Hostel> getAllRooms() {
        return hostelRepository.findAll();
    }

    // Display available rooms
    public List<Hostel> getAvailableRooms() {
        return hostelRepository.findByStudentIsNull();
    }

    // Display occupied rooms
    public List<Hostel> getOccupiedRooms() {
        return hostelRepository.findByStudentIsNotNull();
    }

    // Filter rooms by floor
    public List<Hostel> getRoomsByFloor(Integer floor) {
        return hostelRepository.findByFloor(floor);
    }

    // Allocate an available room to a student
    @Transactional
    public Hostel allocateRoom(Long roomId, Long studentId) {

        Hostel room = hostelRepository.findById(roomId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Room not found"));

        Student student = studentRepository.findById(studentId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Student not found"));

        if (room.getStudent() != null) {
            throw new IllegalStateException("Room is already occupied");
        }
        if (hostelRepository.existsByStudentStudentId(studentId)) {
            throw new IllegalStateException("This student already has a room allocation");
        }

        room.setStudent(student);

        return hostelRepository.save(room);
    }

    // Modify an existing room allocation
    @Transactional
    public Hostel modifyAllocation(Long roomId, Long newStudentId) {

        Hostel room = hostelRepository.findById(roomId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Room not found"));

        Student student = studentRepository.findById(newStudentId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Student not found"));

        if (room.getStudent() == null) {
            throw new IllegalStateException("Room is not currently allocated");
        }
        if (!room.getStudent().getStudentId().equals(newStudentId)
                && hostelRepository.existsByStudentStudentIdAndIdNot(newStudentId, roomId)) {
            throw new IllegalStateException("This student already has another room allocation");
        }

        room.setStudent(student);

        return hostelRepository.save(room);
    }

    // Remove an allocation and make the room available
    @Transactional
    public Hostel vacateRoom(Long roomId) {

        Hostel room = hostelRepository.findById(roomId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Room not found"));

        if (room.getStudent() == null) {
            throw new IllegalStateException("Room is already vacant");
        }

        room.setStudent(null);

        return hostelRepository.save(room);
    }
}
