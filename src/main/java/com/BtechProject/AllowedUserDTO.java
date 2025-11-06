package com.BtechProject;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;


@Data
@AllArgsConstructor
public class AllowedUserDTO {

    private String username;
    private List<String> allowedIps;
}
