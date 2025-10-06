package ru.praktikum.pojos;

import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@NoArgsConstructor

public class OrderPojo {

    private List<String> ingredients;
    private String accessToken;

}