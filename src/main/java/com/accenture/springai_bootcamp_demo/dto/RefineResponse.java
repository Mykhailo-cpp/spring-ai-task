package com.accenture.springai_bootcamp_demo.dto;

/**
 * Result of the multi-agent refine workflow. Exposes the intermediate stages
 * (draft, critique) alongside the final answer so the pipeline is visible, plus
 * the refreshed chat that the final answer was saved into.
 */
public record RefineResponse(
        String draft,
        String critique,
        String finalAnswer,
        ChatDto chat) {
}