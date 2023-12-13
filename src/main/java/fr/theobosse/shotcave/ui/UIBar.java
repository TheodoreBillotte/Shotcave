package fr.theobosse.shotcave.ui;

public class UIBar {
    private int barSize;
    private String colorFilled;
    private String colorEmpty;
    private String segmentFilled;
    private String segmentEmpty;
    private String highlightColor;
    private int separatorInterval;
    private String separatorString;

    public UIBar() {
        this(10);
    }

    public UIBar(int barSize) {
        this.barSize = barSize;

        this.colorFilled = "§f";
        this.colorEmpty = "§0";
        this.segmentFilled = "|";
        this.segmentEmpty = "|";

        this.highlightColor = "§f";

        this.separatorInterval = 0;
        this.separatorString = " ";
    }

    public String getString(double value, double maxValue) {
        return this.getString(value / maxValue);
    }

    public String getString(double ratio) {
        int numBars = (int) Math.round(ratio * barSize);
        StringBuilder barStr = new StringBuilder(barSize);

        barStr.append(colorFilled);
        boolean changedColor = false;
        for (int i = 1; i <= barSize; i++) {
            if (i <= numBars) {
                if (i == numBars)
                    barStr.append(highlightColor);
                barStr.append(segmentFilled);

            } else {
                if (!changedColor)
                    barStr.append(colorEmpty);
                changedColor = true;
                barStr.append(segmentEmpty);
            }

            if (separatorInterval != 0 && i % separatorInterval == 0) {
                barStr.append(separatorString);
            }
        }
        return barStr.toString();
    }

    public int getBarSize() {
        return barSize;
    }

    public UIBar setBarSize(int barSize) {
        this.barSize = barSize;
        return this;
    }

    public String getColorFilled() {
        return colorFilled;
    }

    public UIBar setColorFilled(String colorFilled) {
        this.colorFilled = colorFilled;
        return this;
    }

    public String getColorEmpty() {
        return colorEmpty;
    }

    public UIBar setColorEmpty(String colorEmpty) {
        this.colorEmpty = colorEmpty;
        return this;
    }

    public String getSegmentFilled() {
        return segmentFilled;
    }

    public UIBar setSegmentFilled(String segmentFilled) {
        this.segmentFilled = segmentFilled;
        return this;
    }

    public String getSegmentEmpty() {
        return segmentEmpty;
    }

    public UIBar setSegmentEmpty(String segmentEmpty) {
        this.segmentEmpty = segmentEmpty;
        return this;
    }

    public String getHighlightColor() {
        return highlightColor;
    }

    public UIBar setHighlightColor(String highlightColor) {
        this.highlightColor = highlightColor;
        return this;
    }

    public int getSeparatorInterval() {
        return separatorInterval;
    }

    public UIBar setSeparatorInterval(int separatorInterval) {
        this.separatorInterval = separatorInterval;
        return this;
    }

    public String getSeparatorString() {
        return separatorString;
    }

    public UIBar setSeparatorString(String separatorString) {
        this.separatorString = separatorString;
        return this;
    }
}
