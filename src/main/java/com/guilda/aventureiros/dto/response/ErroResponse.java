package com.guilda.aventureiros.dto.response;

import java.util.List;

public record ErroResponse(String mensagem, List<String> detalhes) {}
