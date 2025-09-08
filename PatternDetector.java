import java.util.List;

public class PatternDetector {



    private static boolean isApproximatelyEqual(double a, double b, double tolerance) {
        return Math.abs(a - b) <= (tolerance * Math.max(Math.abs(a), Math.abs(b)));

    }


    private static boolean isLessThanWithTolerance(double a, double b, double tolerance) {
        return a < b || isApproximatelyEqual(a, b, tolerance);

    }

    private static boolean isGreaterThanWithTolerance(double a, double b, double tolerance) {
        return a > b || isApproximatelyEqual(a, b, tolerance);

    }


    public static boolean firstModel(List<DataPoint> dataPoints, double tolerance) {
        if (dataPoints.size() < 8) return false;

        int size = dataPoints.size();
        int tramo = size / 4;


        // Dividir en tramos
        List<DataPoint> t1 = dataPoints.subList(0, tramo);
        List<DataPoint> t2 = dataPoints.subList(tramo, tramo * 2);
        List<DataPoint> t3 = dataPoints.subList(tramo * 2, tramo * 3);
        List<DataPoint> t4 = dataPoints.subList(tramo * 3, size);

        // Valores clave
        double initialValue = t1.get(0).getValue();

        double min1 = t1.stream().mapToDouble(DataPoint::getValue).min().orElse(0);
        double min3 = t3.stream().mapToDouble(DataPoint::getValue).min().orElse(0);

        double max2 = t2.stream().mapToDouble(DataPoint::getValue).max().orElse(0);
        double max4 = t4.stream().mapToDouble(DataPoint::getValue).max().orElse(0);



        boolean t1Down = isDown(t1, tolerance);
        boolean t2Up = isUp(t2, tolerance) && isLessThanWithTolerance(max2,initialValue, tolerance);
        boolean t3Down = isDown(t3, tolerance) && isGreaterThanWithTolerance( min3,min1,tolerance);
        boolean t4Up = isUp(t4, tolerance) && isGreaterThanWithTolerance( max2,max4,tolerance);
        return t1Down && t2Up && t3Down && t4Up;



    }

    public static boolean secondModel(List<DataPoint> dataPoints, double tolerance) {
        if (dataPoints.size() < 8) return false;

        int size = dataPoints.size();
        int tramo = size / 4;


        List<DataPoint> t1 = dataPoints.subList(0, tramo);
        List<DataPoint> t2 = dataPoints.subList(tramo, tramo * 2);
        List<DataPoint> t3 = dataPoints.subList(tramo * 2, tramo * 3);
        List<DataPoint> t4 = dataPoints.subList(tramo * 3, size);

        double initialValue = t1.get(0).getValue();
        double min1 = t1.stream().mapToDouble(DataPoint::getValue).min().orElse(0);
        double min3 = t3.stream().mapToDouble(DataPoint::getValue).min().orElse(0);

        double max2 = t2.stream().mapToDouble(DataPoint::getValue).max().orElse(0);
        double max4 = t4.stream().mapToDouble(DataPoint::getValue).max().orElse(0);

        boolean t1Down = isDown(t1, tolerance);
        boolean t2Up= isUp(t2, tolerance) && isApproximatelyEqual(initialValue, max2,tolerance);
        boolean t3Down= isDown(t3, tolerance) && isGreaterThanWithTolerance( min3,min1,tolerance);
        boolean t4Up= isUp(t4, tolerance) && isApproximatelyEqual(max4,initialValue,tolerance);
        return t1Down && t2Up && t3Down && t4Up;
    }

    public static boolean thirdModel(List<DataPoint> dataPoints, double tolerance) {
        if (dataPoints.size() < 10) return false;

        int size = dataPoints.size();
        int tramo = size / 5;

        // Dividir en 5 tramos
        List<DataPoint> t1 = dataPoints.subList(0, tramo);
        List<DataPoint> t2 = dataPoints.subList(tramo, tramo * 2);
        List<DataPoint> t3 = dataPoints.subList(tramo * 2, tramo * 3);
        List<DataPoint> t4 = dataPoints.subList(tramo * 3, tramo * 4);
        List<DataPoint> t5 = dataPoints.subList(tramo * 4, size);


        double initialValue = t1.get(0).getValue();
        double maxT1 = t1.stream().mapToDouble(DataPoint::getValue).max().orElse(initialValue);
        double minT2 = t2.stream().mapToDouble(DataPoint::getValue).min().orElse(initialValue);
        double maxT3 = t3.stream().mapToDouble(DataPoint::getValue).max().orElse(0);
        double minT4 = t4.stream().mapToDouble(DataPoint::getValue).min().orElse(0);
        double maxT5 = t5.stream().mapToDouble(DataPoint::getValue).max().orElse(0);


        boolean t1Up = isUp(t1, tolerance) ;
        boolean t2Down =isDown(t2, tolerance) ;
        boolean t3Up = isUp(t3, tolerance) && isApproximatelyEqual( maxT3, maxT1,tolerance) ;
        boolean t4Down = isDown(t4, tolerance) && isGreaterThanWithTolerance( minT4, minT2,tolerance);
        boolean t5Up = isUp(t5, tolerance) && isApproximatelyEqual( maxT5,maxT1,tolerance);

        return t1Up && t2Down && t3Up && t4Down && t5Up;


    }


    private static boolean isUp(List<DataPoint> tramo, double tolerance) {
        for (int i = 1; i < tramo.size(); i++) {
            double prev = tramo.get(i - 1).getValue();
            double curr = tramo.get(i).getValue();
            if (curr + tolerance * Math.abs(prev) < prev) {
                return false;
            }
        }
        return true;
    }


    private static boolean isDown(List<DataPoint> tramo, double tolerance) {
        for (int i = 1; i < tramo.size(); i++) {
            double prev = tramo.get(i - 1).getValue();
            double curr = tramo.get(i).getValue();
            if (curr - tolerance * Math.abs(prev) > prev) {
                return false;
            }
        }
        return true;
    }




   }
