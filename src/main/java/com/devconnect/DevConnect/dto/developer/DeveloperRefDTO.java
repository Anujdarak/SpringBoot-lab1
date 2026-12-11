package com.devconnect.DevConnect.dto.developer;

/** Minimal reference to a developer, e.g. a project's owner. Avoids nesting the full entity graph. */
public record DeveloperRefDTO(Long id, String name) {
}
