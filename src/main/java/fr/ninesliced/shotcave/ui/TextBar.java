package fr.ninesliced.shotcave.ui;

public class TextBar {
    private int barSize;
    private String colorFilled;
    private String colorEmpty;
    private String segmentFilled;
    private String segmentEmpty;
    private String highlightColor;
    private int separatorInterval;
    private String separatorString;

    public TextBar() {
        this(10);
    }

    public TextBar(int barSize) {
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

    public TextBar setBarSize(int barSize) {
        this.barSize = barSize;
        return this;
    }

    public String getColorFilled() {
        return colorFilled;
    }

    public TextBar setColorFilled(String colorFilled) {
        this.colorFilled = colorFilled;
        return this;
    }

    public String getColorEmpty() {
        return colorEmpty;
    }

    public TextBar setColorEmpty(String colorEmpty) {
        this.colorEmpty = colorEmpty;
        return this;
    }

    public String getSegmentFilled() {
        return segmentFilled;
    }

    public TextBar setSegmentFilled(String segmentFilled) {
        this.segmentFilled = segmentFilled;
        return this;
    }

    public String getSegmentEmpty() {
        return segmentEmpty;
    }

    public TextBar setSegmentEmpty(String segmentEmpty) {
        this.segmentEmpty = segmentEmpty;
        return this;
    }

    public String getHighlightColor() {
        return highlightColor;
    }

    public TextBar setHighlightColor(String highlightColor) {
        this.highlightColor = highlightColor;
        return this;
    }

    public int getSeparatorInterval() {
        return separatorInterval;
    }

    public TextBar setSeparatorInterval(int separatorInterval) {
        this.separatorInterval = separatorInterval;
        return this;
    }

    public String getSeparatorString() {
        return separatorString;
    }

    public TextBar setSeparatorString(String separatorString) {
        this.separatorString = separatorString;
        return this;
    }
}
