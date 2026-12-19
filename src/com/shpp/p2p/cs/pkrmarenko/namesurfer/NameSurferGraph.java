package com.shpp.p2p.cs.pkrmarenko.namesurfer;

/*
 * File: NameSurferGraph.java
 * ---------------------------
 * This class represents the canvas on which the graph of
 * names is drawn. This class is responsible for updating
 * (redrawing) the graphs whenever the list of entries changes
 * or the window is resized.
 */

import acm.graphics.GCanvas;
import acm.graphics.GLabel;
import acm.graphics.GLine;
import acm.graphics.GOval;

import java.awt.*;
import java.awt.event.ComponentEvent;
import java.awt.event.ComponentListener;
import java.util.ArrayList;

public class NameSurferGraph extends GCanvas
        implements NameSurferConstants, ComponentListener {

    // List of entries received from the database
    private final ArrayList<NameSurferEntry> graph = new ArrayList<>();

    // Array used for storing graph colors as well as grid elements
    private final Color[] colors = new Color[]{Color.BLUE, Color.RED, Color.MAGENTA, Color.BLACK};

    private boolean grid = true;

    /**
     * Creates a new NameSurferGraph object that displays the data.
     */
    public NameSurferGraph() {
        addComponentListener(this);
    }

    /**
     * Clears the list of name surfer entries stored inside this class.
     */
    public void clear() {
        graph.clear();
        update();
    }

    /**
     * Adds a new NameSurferEntry to the list of entries on the display.
     * Note that this method does not actually draw the graph, but
     * simply stores the entry; the graph is drawn by calling update.
     */
    public void addEntry(NameSurferEntry entry) {
        if (entry != null && !graph.contains(entry)) {
            graph.add(entry);
            update();
        }
    }

    public void deleteGrid() {
        grid = !grid;
        update();
    }

    /**
     * Updates the display image by deleting all the graphical objects
     * from the canvas and then reassembling the display according to
     * the list of entries. Your application must call update after
     * calling either clear or addEntry; update is also called whenever
     * the size of the canvas changes.
     */
    public void update() {
        removeAll();
        if (grid) {
            createGridForGraph();
        }
        drawGraphName();
    }

    /**
     * Draws the application grid with decade indicators and boundary lines.
     */
    private void createGridForGraph() {
        double plotWidth = getWidth() - GRAPH_MARGIN_SIZE * 2.0;
        double decadeWidth = plotWidth / N_DECADES;

        createHorizontalBoundaryLines();
        createVerticalLines(decadeWidth);
    }

    private void createHorizontalBoundaryLines() {
        double left = GRAPH_MARGIN_SIZE;
        double right = getWidth() - GRAPH_MARGIN_SIZE;
        double top = GRAPH_MARGIN_SIZE;
        double bottom = getHeight() - GRAPH_MARGIN_SIZE;

        createLine(left, top, right, top, COLOR_LINE);
        createLine(left, bottom, right, bottom, COLOR_LINE);
    }

    private void createVerticalLines(double decadeWidth) {
        double top = GRAPH_MARGIN_SIZE / 2.0;
        double bottom = getHeight() - GRAPH_MARGIN_SIZE / 2.0;

        for (int i = 0; i < N_DECADES; i++) {
            double x = GRAPH_MARGIN_SIZE + i * decadeWidth;
            int decade = START_DECADE + i * INTERVAL_BETWEEN_YEARS;

            createLine(x, top, x, bottom, COLOR_LINE);
            createLabel(Integer.toString(decade), x, bottom, MOVE_TEXT, MOVE_TEXT, SIZE_TEXT_AGE_NAME, FIELD_COLOR);
        }
    }

    /**
     * Draws the graph lines and data points based on the ranks of each name entry.
     */
    private void drawGraphName() {
        // Variables modified at each loop iteration to construct the next step of the graph
        double lineSpacing = (getWidth() - GRAPH_MARGIN_SIZE * 2.0) / N_DECADES;
        double newline = GRAPH_MARGIN_SIZE;
        int decade = START_DECADE;

        for (int j = 0; j < N_DECADES; j++) {

            for (int i = 0; i < graph.size(); i++) {
                drawNameAtDecade(i, newline, decade);
                if (decade != START_DECADE) {
                    drawLineToPreviousDecade(i, decade, newline, lineSpacing);
                }
            }

            newline += lineSpacing;
            decade += INTERVAL_BETWEEN_YEARS;
        }
    }

    /**
     * Create a graph line starting from the second decade to use the previous value
     * and avoid going out of array bounds.
     * Drawing is performed using the points obtained for rendering the name.
     *
     * @param i
     * @param decade
     * @param newline
     */
    private void drawLineToPreviousDecade(int i, int decade, double newline, double width) {

        double pointOfRank1 = pointOfGraph(graph.get(i), decade - INTERVAL_BETWEEN_YEARS);
        double pointOfName = pointOfGraph(graph.get(i), decade);

        createLine(newline, pointOfName, newline - width,
                pointOfRank1, colors[i % COLORS_COUNT]);
    }

    private void drawNameAtDecade(int i, double newline, int decade) {
        String name = graph.get(i).getName();
        int rank =graph.get(i).getRank(decade);
        double pointOfName = pointOfGraph(graph.get(i), decade);

        createLabel(name, newline, pointOfName, 0, HEIGHT_NAME, SIZE_TEXT_AGE_NAME, colors[i % COLORS_COUNT]);
        createOval(newline, pointOfName, colors[i % COLORS_COUNT],rank);
    }


    /**
     * Calculates the Y-axis coordinate height for a name's rank point
     * to build the graph and display the name properly.
     *
     * @param nameEntry the object storing name data located within the graph array
     * @param decade    the year for which the point height on the coordinate axis is calculated
     *                  //     * @param time      the time interval offset used for the graph segment
     * @return the Y-axis coordinate height for the point
     */
    public double pointOfGraph(NameSurferEntry nameEntry, int decade) {
        int rank = nameEntry.getRank(decade);
        if (rank != 0) {
            return GRAPH_MARGIN_SIZE + ((rank - 1.0) / (MAX_RANK - 1.0)) * ((getHeight() - GRAPH_MARGIN_SIZE) - GRAPH_MARGIN_SIZE);
        } else {
            return getHeight() - GRAPH_MARGIN_SIZE;
        }
    }

    public void componentHidden(ComponentEvent e) {
    }

    public void componentMoved(ComponentEvent e) {
    }

    public void componentResized(ComponentEvent e) {
        update();
    }

    public void componentShown(ComponentEvent e) {
    }

    private void createLine(double x, double y, double x2, double y2, Color color) {
        GLine line = new GLine(x, y, x2, y2);
        line.setColor(color);
        add(line);
    }

    /**
     * Creates and displays a new text label on the graph with specified positioning and styling.
     *
     * @param text       the string text to display
     * @param x          the base X coordinate
     * @param y          the base Y coordinate
     * @param heightForX additional offset added to the X coordinate
     * @param heightForY additional offset added to the Y coordinate
     * @param size       the font size of the label text
     */
    private void createLabel(String text, double x, double y, double heightForX, double heightForY, int size, Color color) {
        GLabel label = new GLabel(text, x + heightForX, y + heightForY);
        label.setColor(color);
        label.setFont(new Font(FONT_NAME, Font.BOLD, size));
        add(label);
    }

    /**
     * Draws either a filled oval point or a max-rank token symbol depending on the point's position.
     *
     * @param x     the X coordinate of the point
     * @param y     the Y coordinate of the point
     * @param color the fill color for the oval point
     */
    private void createOval(double x, double y, Color color,int rank) {
        if (rank == 0) {
            createLabel(MAX_RANK_TOKEN, x, y, 0, MAX_RANK_TOKEN_Y_OFFSET, MAX_RANK_TOKEN_SIZE, color);
        } else {
            GOval oval = new GOval(x - SIZE_POINT / 2.0, y - SIZE_POINT / 2.0, SIZE_POINT, SIZE_POINT
            );
            oval.setColor(color);
            oval.setFilled(true);
            add(oval);
        }
    }
}
