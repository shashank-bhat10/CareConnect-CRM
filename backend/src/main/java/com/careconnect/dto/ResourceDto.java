package com.careconnect.dto;
import java.util.Map;
/** Explicit API representation. Internal entities and credential fields are never serialized. */
public record ResourceDto(Long id, Map<String,Object> fields) {}
