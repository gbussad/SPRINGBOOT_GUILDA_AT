package com.guilda.aventureiros.marketplace;

import java.util.List;
import java.util.Map;

public record AgregacaoResponse(String campo, Map<String, Long> contagens) {}
