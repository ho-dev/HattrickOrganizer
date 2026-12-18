package module.playeroverview;

import core.gui.RefreshManager;
import core.gui.Refreshable;
import core.gui.comp.panel.DoubleLabelPanel;
import core.gui.comp.panel.ImagePanel;
import core.gui.theme.HOColorName;
import core.gui.theme.ThemeManager;
import core.model.TranslationFacility;
import core.model.UserParameter;
import core.util.Helper;

import javax.swing.*;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

/**
 * This panel displays team summary below the list of players in the squad.
 */
public class TeamSummaryPanel extends ImagePanel implements ChangeListener, Refreshable {

    private final DoubleLabelPanel numPlayerLabel = new DoubleLabelPanel();
    private final DoubleLabelPanel averageAgeLabel = new DoubleLabelPanel();
    private final DoubleLabelPanel averageSalaryLabel = new DoubleLabelPanel();
    private final DoubleLabelPanel totalTsiLabel = new DoubleLabelPanel();
    private final DoubleLabelPanel averageTsiLabel = new DoubleLabelPanel();
    private final DoubleLabelPanel averageStaminaLabel = new DoubleLabelPanel();
    private final DoubleLabelPanel averageFormLabel = new DoubleLabelPanel();
    private final TeamSummaryModel model;
    private final ComparisonPlayerSelectionPanel comparisonPlayerSelectionPanel;
    private final PlayerOverviewTableModel playerOverviewTableModel;

    public TeamSummaryPanel(TeamSummaryModel model, PlayerOverviewTableModel playerOverviewTableModel, ComparisonPlayerSelectionPanel comparisonPlayerSelectionPanel) {
        this.model = model;
        this.playerOverviewTableModel = playerOverviewTableModel;
        this.comparisonPlayerSelectionPanel = comparisonPlayerSelectionPanel;
        initComponents();
        RefreshManager.instance().registerRefreshable(this);
        reInit();
    }

    private void initComponents() {
        setBorder(BorderFactory.createEmptyBorder(2, 5, 2, 5));

        final BoxLayout layout = new BoxLayout(this, BoxLayout.LINE_AXIS);
        this.setLayout(layout);

        createField(TranslationFacility.tr("ls.team.numplayers"), numPlayerLabel);
        createField(TranslationFacility.tr("ls.team.averageage"), averageAgeLabel);
        createField(TranslationFacility.tr("ls.team.averagesalary"), averageSalaryLabel);
        createField(TranslationFacility.tr("ls.team.totaltsi"), totalTsiLabel);
        createField(TranslationFacility.tr("ls.team.averagetsi"), averageTsiLabel);
        createField(TranslationFacility.tr("ls.team.averagestamina"), averageStaminaLabel);
        createField(TranslationFacility.tr("ls.team.averageform"), averageFormLabel);
    }

    private void createField(String labelName, JComponent fieldLabel) {
        var label = new JLabel(labelName);
        var preferredSize = label.getPreferredSize();
        preferredSize.height=fieldLabel.getPreferredSize().height;
        label.setPreferredSize(preferredSize);
        label.setAlignmentY(TOP_ALIGNMENT);
        fieldLabel.setAlignmentY(TOP_ALIGNMENT);
        this.add(label);
        this.add(fieldLabel);
    }

    private void setComparisonField(Number val, DoubleLabelPanel label, int numDecimals) {
        if (val != null && val.floatValue() != 0.0) {
            JLabel rightLabel = new JLabel();

            String value;
            if (numDecimals == 0) {
                value = Helper.getNumberFormat( numDecimals)
                        .format(Helper.round(val.intValue(), numDecimals));
            } else {
                value = Helper.getNumberFormat( numDecimals)
                        .format(Helper.round(val.floatValue(), numDecimals));
            }
            if (val.floatValue() > 0.0) {
                value = "+" + value;
                rightLabel.setForeground(ThemeManager.getColor(HOColorName.TABLEENTRY_IMPROVEMENT_FG));
            } else {
                rightLabel.setForeground(ThemeManager.getColor(HOColorName.TABLEENTRY_DECLINE_FG));
            }
            rightLabel.setText(value);

            label.setRightLabel(rightLabel);
        } else {
            label.setRightLabel(new JLabel());
        }
    }

    @Override
    public void reInit() {
        model.setComparisonPlayers(model.getPlayers());
        model.setPlayers(playerOverviewTableModel.getPlayers());
        display();
    }

    private void display() {
        TeamSummaryModel.TeamStatistics stats = model.getTeamStatistics();
        TeamSummaryModel.TeamStatistics comparisonStats = model.getComparisonTeamStatistics();

        JLabel numPlayerLeftLabel = new JLabel();
        numPlayerLeftLabel.setText(String.valueOf(stats.numPlayers));
        numPlayerLabel.setLeftLabel(numPlayerLeftLabel);

        setComparisonField(comparisonStats.numPlayers, numPlayerLabel, 0);

        JLabel averageAgeLeftLabel = new JLabel();
        averageAgeLeftLabel.setText(Helper.getNumberFormat( 1)
                .format(Helper.round(stats.averageAge, 1)));
        averageAgeLabel.setLeftLabel(averageAgeLeftLabel);

        setComparisonField(comparisonStats.averageAge, averageAgeLabel, 2);

        JLabel averageSalaryLeftLabel = new JLabel();
        averageSalaryLeftLabel.setText(stats.averageSalary.toLocaleString());
        averageSalaryLabel.setLeftLabel(averageSalaryLeftLabel);

        setComparisonField(comparisonStats.averageSalary.toLocale(), averageSalaryLabel, 0);

        JLabel totalTsiLeftLabel = new JLabel();
        totalTsiLeftLabel.setText(Helper.getNumberFormat( 0)
                .format(Helper.round(stats.totalTsi, 0)));
        totalTsiLabel.setLeftLabel(totalTsiLeftLabel);

        setComparisonField(comparisonStats.totalTsi, totalTsiLabel, 0);

        JLabel averageTsiLeftLabel = new JLabel();
        averageTsiLeftLabel.setText(Helper.getNumberFormat( UserParameter.instance().nbDecimals)
                .format(Helper.round(stats.averageTsi, 2)));
        averageTsiLabel.setLeftLabel(averageTsiLeftLabel);

        setComparisonField(comparisonStats.averageTsi, averageTsiLabel, 0);

        JLabel averageStaminaLeftLabel = new JLabel();
        averageStaminaLeftLabel.setText(Helper.getNumberFormat( UserParameter.instance().nbDecimals)
                .format(Helper.round(stats.averageStamina, 2)));
        averageStaminaLabel.setLeftLabel(averageStaminaLeftLabel);

        setComparisonField(comparisonStats.averageStamina, averageStaminaLabel, 2);

        JLabel averageFormLeftLabel = new JLabel();
        averageFormLeftLabel.setText(Helper.getNumberFormat( UserParameter.instance().nbDecimals)
                .format(Helper.round(stats.averageForm, 2)));
        averageFormLabel.setLeftLabel(averageFormLeftLabel);

        setComparisonField(comparisonStats.averageForm, averageFormLabel, 2);
    }

    @Override
    public void stateChanged(ChangeEvent e) {
        var comparisonPlayers = comparisonPlayerSelectionPanel.getSelectedPlayerDevelopmentStage();
        if (comparisonPlayers != null) {
            model.setComparisonPlayers(comparisonPlayers);
            display();
        }
    }

    @Override
    public void refresh() {
    }
}
