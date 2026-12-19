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

/**
 * Drawing canvas that renders decade grids, rank curves, data markers,
 * and name labels for tracked {@link NameSurferEntry} records.
 */
public class NameSurferGraph extends GCanvas
        implements NameSurferConstants, ComponentListener {

    // Entries currently plotted on the graph
    private final ArrayList<NameSurferEntry> graph = new ArrayList<>();

    // Palette cycled across plotted name series
    private final Color[] colors = new Color[]{Color.BLUE, Color.RED, Color.MAGENTA, Color.BLACK};

    // Controls whether background grid lines and decade labels are drawn
    private boolean grid = true;

    /**
     * Creates a new {@code NameSurferGraph} and registers it as its own component listener
     * so resize events trigger a redraw.
     */
    public NameSurferGraph() {
        addComponentListener(this);
    }

    /**
     * Clears all plotted name entries from the graph and redraws the canvas.
     */
    public void clear() {
        graph.clear();
        update();
    }

    /**
     * Adds a new {@link NameSurferEntry} to the display list if it is non-null and not already present,
     * then redraws the canvas.
     *
     * @param entry the name entry to add to the graph
     */
    public void addEntry(NameSurferEntry entry) {
        if (entry != null && !graph.contains(entry)) {
            graph.add(entry);
            update();
        }
    }

    /**
     * Toggles grid visibility on or off and redraws the graph.
     */
    public void deleteGrid() {
        grid = !grid;
        update();
    }

    /**
     * Updates the display image by removing all graphical objects from the canvas
     * and reassembling the grid (if enabled) and plotted name curves.
     */
    public void update() {
        removeAll();
        if (grid) {
            createGridForGraph();
        }
        drawGraphName();
    }

    /**
     * Draws the plot boundaries, vertical decade columns, and decade labels.
     */
    private void createGridForGraph() {
        double plotWidth = getWidth() - GRAPH_MARGIN_SIZE * 2.0;
        double decadeWidth = plotWidth / N_DECADES;

        createHorizontalBoundaryLines();
        createVerticalLines(decadeWidth);
    }

    /**
     * Draws the top and bottom horizontal border lines of the plotting area.
     */
    private void createHorizontalBoundaryLines() {
        double left = GRAPH_MARGIN_SIZE;
        double right = getWidth() - GRAPH_MARGIN_SIZE;
        double top = GRAPH_MARGIN_SIZE;
        double bottom = getHeight() - GRAPH_MARGIN_SIZE;

        createLine(left, top, right, top, COLOR_LINE);
        createLine(left, bottom, right, bottom, COLOR_LINE);
    }

    /**
     * Draws vertical guide lines and year labels for each decade.
     *
     * @param decadeWidth horizontal spacing allocated to each decade column
     */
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
     * Draws all plotted name series, markers, labels, and connecting lines across every decade.
     */
    private void drawGraphName() {
        // Advance X position and decade year together across columns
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
     * Draws a segment connecting the current decade's rank point to the previous decade's point
     * for the {@code i}-th entry.
     *
     * @param i       index of the entry in {@code graph}
     * @param decade  current decade year
     * @param newline X coordinate for the current decade
     * @param width   horizontal distance between consecutive decades
     */
    private void drawLineToPreviousDecade(int i, int decade, double newline, double width) {
        double pointOfRank1 = pointOfGraph(graph.get(i), decade - INTERVAL_BETWEEN_YEARS);
        double pointOfName = pointOfGraph(graph.get(i), decade);

        createLine(newline, pointOfName, newline - width,
                pointOfRank1, colors[i % COLORS_COUNT]);
    }

    /**
     * Draws the name label and rank marker for the {@code i}-th entry at the given decade.
     *
     * @param i       index of the entry in {@code graph}
     * @param newline X coordinate for the current decade
     * @param decade  decade year being rendered
     */
    private void drawNameAtDecade(int i, double newline, int decade) {
        String name = graph.get(i).getName();
        int rank = graph.get(i).getRank(decade);
        double pointOfName = pointOfGraph(graph.get(i), decade);

        createLabel(name, newline, pointOfName, 0, HEIGHT_NAME, SIZE_TEXT_AGE_NAME, colors[i % COLORS_COUNT]);
        createOval(newline, pointOfName, colors[i % COLORS_COUNT], rank);
    }

    /**
     * Computes the Y coordinate for a name's rank in a given decade.
     * Unranked entries ({@code rank == 0}) are anchored along the bottom margin.
     *
     * @param nameEntry entry containing historical rank data
     * @param decade    decade year to plot
     * @return Y coordinate on the canvas
     */
    public double pointOfGraph(NameSurferEntry nameEntry, int decade) {
        int rank = nameEntry.getRank(decade);
        if (rank != 0) {
            return GRAPH_MARGIN_SIZE + ((rank - 1.0) / (MAX_RANK - 1.0)) * ((getHeight() - GRAPH_MARGIN_SIZE) - GRAPH_MARGIN_SIZE);
        } else {
            return getHeight() - GRAPH_MARGIN_SIZE;
        }
    }

    /** {@inheritDoc} */
    @Override
    public void componentHidden(ComponentEvent e) {
    }

    /** {@inheritDoc} */
    @Override
    public void componentMoved(ComponentEvent e) {
    }

    /**
     * Redraws the graph whenever the canvas is resized.
     *
     * @param e component resize event
     */
    @Override
    public void componentResized(ComponentEvent e) {
        update();
    }

    /** {@inheritDoc} */
    @Override
    public void componentShown(ComponentEvent e) {
    }

    /**
     * Creates and adds a colored line segment to the canvas.
     *
     * @param x     starting X coordinate
     * @param y     starting Y coordinate
     * @param x2    ending X coordinate
     * @param y2    ending Y coordinate
     * @param color stroke color
     */
    private void createLine(double x, double y, double x2, double y2, Color color) {
        GLine line = new GLine(x, y, x2, y2);
        line.setColor(color);
        add(line);
    }

    /**
     * Creates and adds a styled text label at an offset from {@code (x, y)}.
     *
     * @param text     label text to display
     * @param x        base X coordinate
     * @param y        base Y coordinate
     * @param heightForX horizontal offset applied to {@code x}
     * @param heightForY vertical offset applied to {@code y}
     * @param size     bold font size
     * @param color    text color
     */
    private void createLabel(String text, double x, double y, double heightForX, double heightForY, int size, Color color) {
        GLabel label = new GLabel(text, x + heightForX, y + heightForY);
        label.setColor(color);
        label.setFont(new Font(FONT_NAME, Font.BOLD, size));
        add(label);
    }

    /**
     * Draws either a filled circular marker for ranked entries or the unranked token symbol
     * when {@code rank == 0}.
     *
     * @param x     X coordinate of the data point
     * @param y     Y coordinate of the data point
     * @param color color used for the marker or token
     * @param rank  rank value for the current decade (0 indicates unranked)
     */
    private void createOval(double x, double y, Color color, int rank) {
        if (rank == 0) {
            createLabel(MAX_RANK_TOKEN, x, y, 0, MAX_RANK_TOKEN_Y_OFFSET, MAX_RANK_TOKEN_SIZE, color);
        } else {
            GOval oval = new GOval(x - SIZE_POINT / 2.0, y - SIZE_POINT / 2.0, SIZE_POINT, SIZE_POINT);
            oval.setColor(color);
            oval.setFilled(true);
            add(oval);
        }
    }
}
