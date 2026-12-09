package com.manageitout.candidate_tracker.dao;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.manageitout.candidate_tracker.models.Note;

public interface NoteRepository extends JpaRepository<Note, Integer> {

	List<Note> findByApplicationId(Integer applicationId);
}
