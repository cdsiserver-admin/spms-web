package com.cdsi.spms.dto;

import java.util.List;

import com.cdsi.spms.model.Actor;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FlexDatalistResult {

    private List<Actor> results;
}
