package com.backend.hackforge.dto.response;

import java.util.List;

public record EventView(Long id, String title, List<Long> judgeIds){}