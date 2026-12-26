package com.resumeanalyzer.dto;

/** One AI-generated interview question with the category it falls in and a short answering tip. */
public record InterviewQuestion(String question, String category, String tip) {}
