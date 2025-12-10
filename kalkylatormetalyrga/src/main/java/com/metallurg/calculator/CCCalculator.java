package com.metallurg.calculator;

import java.util.HashMap;
import java.util.Map;

public class CCCalculator {

    public static class CCCalculationResult {
        private double crossSection; // мм²
        private double productivity; // т/ч
        private double metallurgicalLength; // м
        private double totalWater; // м³/ч
        private double moldWater; // м³/ч
        private double secondaryWater; // м³/ч

        public CCCalculationResult(double crossSection, double productivity,
                                   double metallurgicalLength, double totalWater,
                                   double moldWater, double secondaryWater) {
            this.crossSection = crossSection;
            this.productivity = productivity;
            this.metallurgicalLength = metallurgicalLength;
            this.totalWater = totalWater;
            this.moldWater = moldWater;
            this.secondaryWater = secondaryWater;
        }

        // Геттеры
        public double getCrossSection() { return crossSection; }
        public double getProductivity() { return productivity; }
        public double getMetallurgicalLength() { return metallurgicalLength; }
        public double getTotalWater() { return totalWater; }
        public double getMoldWater() { return moldWater; }
        public double getSecondaryWater() { return secondaryWater; }
    }

    public CCCalculationResult calculate(String machineType, double billetWidth,
                                         double billetThickness, double castingSpeed,
                                         double waterIntensity) {

        // Валидация
        if (billetWidth <= 0 || billetThickness <= 0 || castingSpeed <= 0 || waterIntensity <= 0) {
            throw new IllegalArgumentException("Все параметры должны быть положительными");
        }

        // 1. Площадь сечения (мм²)
        double crossSection = billetWidth * billetThickness;

        // 2. Производительность (т/ч)
        double areaM2 = crossSection / 1_000_000.0; // мм² → м²
        double steelDensity = 7.85; // т/м³
        double productivity = areaM2 * castingSpeed * steelDensity * 60.0;

        // 3. Металлургическая длина (м) - формула Чворонова
        double k = getSolidificationCoefficient(billetThickness);
        double solidificationTime = Math.pow(billetThickness / k, 2);
        double metallurgicalLength = castingSpeed * solidificationTime;

        // 4. Расход воды (м³/ч)
        double totalWater = productivity * waterIntensity / 1000.0;

        // 5. Распределение воды
        Map<String, Double> waterDistribution = calculateWaterDistribution(totalWater, machineType);
        double moldWater = waterDistribution.get("moldWater");
        double secondaryWater = waterDistribution.get("secondaryWater");

        return new CCCalculationResult(crossSection, productivity, metallurgicalLength,
                totalWater, moldWater, secondaryWater);
    }

    private double getSolidificationCoefficient(double thickness) {
        if (thickness <= 150) return 28.0;
        else if (thickness <= 250) return 26.0;
        else return 24.0;
    }

    private Map<String, Double> calculateWaterDistribution(double totalWater, String machineType) {
        Map<String, Double> water = new HashMap<>();
        double moldWaterRatio;
        double secondaryWaterRatio;

        switch (machineType) {
            case "Радиальная":
                moldWaterRatio = 0.30;
                secondaryWaterRatio = 0.70;
                break;
            case "Горизонтальная":
                moldWaterRatio = 0.35;
                secondaryWaterRatio = 0.65;
                break;
            case "Вертикальная":
                moldWaterRatio = 0.40;
                secondaryWaterRatio = 0.60;
                break;
            case "Криволинейная":
                moldWaterRatio = 0.32;
                secondaryWaterRatio = 0.68;
                break;
            default:
                moldWaterRatio = 0.30;
                secondaryWaterRatio = 0.70;
        }

        water.put("moldWater", totalWater * moldWaterRatio);
        water.put("secondaryWater", totalWater * secondaryWaterRatio);

        return water;
    }

    public Map<String, Double> calculateAsMap(String machineType, double billetWidth,
                                              double billetThickness, double castingSpeed,
                                              double waterIntensity) {

        CCCalculationResult result = calculate(machineType, billetWidth, billetThickness,
                castingSpeed, waterIntensity);

        Map<String, Double> mapResult = new HashMap<>();
        mapResult.put("crossSection", result.getCrossSection());
        mapResult.put("productivity", result.getProductivity());
        mapResult.put("metallurgicalLength", result.getMetallurgicalLength());
        mapResult.put("totalWater", result.getTotalWater());
        mapResult.put("moldWater", result.getMoldWater());
        mapResult.put("secondaryWater", result.getSecondaryWater());

        return mapResult;
    }
}