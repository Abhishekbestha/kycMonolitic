package com.kyc.model.estamp;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class ControlDetail {
    private int ControlID;
    private int AssignedTo;
    private int Left;
    private int Top;
    private int Height;
    private int PageNo;
    private int Width;
}

