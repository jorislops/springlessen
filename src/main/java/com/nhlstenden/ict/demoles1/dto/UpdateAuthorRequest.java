package com.nhlstenden.ict.demoles1.dto;

import java.io.Serializable;

public record UpdateAuthorRequest(String firstname, String lastname, String password, String passwordConfirm) implements Serializable {
}
