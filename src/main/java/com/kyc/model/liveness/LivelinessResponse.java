package com.kyc.model.liveness;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class LivelinessResponse {
    private String error;
    private boolean isSuccess;
    private Prediction prediction = new Prediction();
    private String objectKey;
    private Face_match face_match = new Face_match();

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class Prediction {
        private String category;
        private Verbose verbose = new Verbose();

        @Data
        @AllArgsConstructor
        @NoArgsConstructor
        public static class Verbose {
            public double spoofPredictionScore;
            public String faceB64;
        }
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class Face_match {
        private boolean matched;
        private String similarity_score = "";
    }

}
