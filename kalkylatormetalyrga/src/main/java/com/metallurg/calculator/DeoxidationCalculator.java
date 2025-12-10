package com.metallurg.calculator;

public class DeoxidationCalculator {

    public static class CalculationResult {
        private double oxygenToRemove; // кг
        private double deoxidizerAmount; // кг
        private double temperatureChange; // °C
        private double cost; // руб

        public CalculationResult() {}

        // Геттеры
        public double getOxygenToRemove() { return oxygenToRemove; }
        public double getDeoxidizerAmount() { return deoxidizerAmount; }
        public double getTemperatureChange() { return temperatureChange; }
        public double getCost() { return cost; }

        // Сеттеры
        public void setOxygenToRemove(double oxygenToRemove) {
            this.oxygenToRemove = oxygenToRemove;
        }

        public void setDeoxidizerAmount(double deoxidizerAmount) {
            this.deoxidizerAmount = deoxidizerAmount;
        }

        public void setTemperatureChange(double temperatureChange) {
            this.temperatureChange = temperatureChange;
        }

        public void setCost(double cost) {
            this.cost = cost;
        }
    }

    public CalculationResult calculate(double steelWeight, double initialOxygen,
                                       double targetOxygen, String deoxidizerType,
                                       double efficiency) {

        if (steelWeight <= 0) {
            throw new IllegalArgumentException("Масса стали должна быть положительной");
        }
        if (initialOxygen <= targetOxygen) {
            throw new IllegalArgumentException("Начальный кислород должен быть больше целевого");
        }
        if (efficiency <= 0 || efficiency > 100) {
            throw new IllegalArgumentException("Эффективность должна быть от 0 до 100%");
        }

        CalculationResult result = new CalculationResult();

        // Конвертация тонн в килограммы
        double steelWeightKg = steelWeight * 1000;

        // 1. Расчет кислорода для удаления (кг)
        double oxygenToRemove = steelWeightKg * (initialOxygen - targetOxygen) / 100.0;
        result.setOxygenToRemove(oxygenToRemove);

        // 2. Получение стехиометрического коэффициента
        double stoichiometricFactor = getStoichiometricFactor(deoxidizerType);

        // 3. Расчет количества раскислителя (кг)
        double deoxidizerAmount = oxygenToRemove * stoichiometricFactor / (efficiency / 100.0);
        result.setDeoxidizerAmount(deoxidizerAmount);

        // 4. Расчет теплового эффекта (°C)
        double heatEffect = getHeatEffect(deoxidizerType); // кДж/кг
        double temperatureChange = (deoxidizerAmount * heatEffect) / (steelWeightKg * 0.8);
        result.setTemperatureChange(temperatureChange);

        // 5. Расчет стоимости (руб)
        double cost = deoxidizerAmount * getPricePerKg(deoxidizerType);
        result.setCost(cost);

        return result;
    }

    private double getStoichiometricFactor(String deoxidizer) {
        if (deoxidizer == null) return 0.5;

        switch (deoxidizer.toUpperCase()) {
            case "AL": return 0.889; // 2Al + 3O = Al₂O₃
            case "SI": return 0.467; // Si + 2O = SiO₂
            case "MN": return 0.348; // Mn + O = MnO
            case "CA": return 0.714; // Ca + O = CaO
            default: return 0.5;
        }
    }

    private double getHeatEffect(String deoxidizer) {
        if (deoxidizer == null) return 20000.0;

        switch (deoxidizer.toUpperCase()) {
            case "AL": return 31000.0; // кДж/кг
            case "SI": return 28000.0;
            case "MN": return 6500.0;
            case "CA": return 32000.0;
            default: return 20000.0;
        }
    }

    private double getPricePerKg(String deoxidizer) {
        if (deoxidizer == null) return 100.0;

        switch (deoxidizer.toUpperCase()) {
            case "AL": return 150.0; // руб/кг
            case "SI": return 80.0;
            case "MN": return 60.0;
            case "CA": return 120.0;
            default: return 100.0;
        }
    }
}