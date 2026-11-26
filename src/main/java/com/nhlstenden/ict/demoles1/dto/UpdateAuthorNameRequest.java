package com.nhlstenden.ict.demoles1.dto;

import java.io.Serializable;

public record UpdateAuthorNameRequest(
        String fullname) implements Serializable {
}
