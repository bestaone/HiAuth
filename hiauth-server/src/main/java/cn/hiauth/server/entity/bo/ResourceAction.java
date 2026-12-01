package cn.hiauth.server.entity.bo;

import jakarta.validation.constraints.NotBlank;

public record ResourceAction(@NotBlank String name, @NotBlank String code) {
}
