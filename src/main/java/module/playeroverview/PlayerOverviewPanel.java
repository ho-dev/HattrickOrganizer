package module.playeroverview;

import core.gui.HOMainFrame;
import core.gui.RefreshManager;
import core.gui.Refreshable;
import core.gui.comp.panel.ImagePanel;
import core.gui.comp.table.PlayersTable;
import core.model.TranslationFacility;
import core.model.UserParameter;
import core.model.player.Player;

import javax.swing.*;
import java.awt.*;
import java.util.Objects;

/**
 * Overview of all the players on the team (main class of the package)
 */
public class PlayerOverviewPanel extends ImagePanel implements Refreshable {

	private JSplitPane horizontalRightSplitPane;
	private JSplitPane verticalSplitPane;
	private PlayerDetailsPanel playerDetailsPanel;
	private SpielerTrainingsSimulatorPanel spielerTrainingsSimulatorPanel;
	private PlayersTable playerOverviewTable;
	private TeamSummaryPanel teamSummaryPanel;
    private ComparisonPlayerSelectionPanel comparisonPlayerSelectionPanel;
    private final PlayerOverviewTableModel playerOverviewTableModel;

    /**
	 * Creates a new player overview. (Players view panel)
	 */
	public PlayerOverviewPanel(PlayerOverviewTableModel playerOverviewTableModel) {
        this.playerOverviewTableModel = playerOverviewTableModel;

		initComponents();
		RefreshManager.instance().registerRefreshable(this);
		this.playerOverviewTable.addListSelectionListener(e -> selectPlayer());

        playerOverviewTableModel.initData();
        if (this.playerOverviewTable.getRowCount() > 0) {
            this.playerOverviewTable.setRowSelectionInterval(0, 0);
        }
    }

	/**
	 * Selects the player
	 */
	public void selectPlayer() {
		var players = this.playerOverviewTable.getSelectedPlayers();
		for (var player : players ) {
			playerDetailsPanel.setPlayer(player);
			spielerTrainingsSimulatorPanel.setSpieler(player);
		}
	}

	/**
	 * Returns the current Divider Locations so they can be stored.
	 */
	public final int[] getDividerLocations() {
		int[] locations = new int[3];
		locations[0] = 0;
		locations[1] = horizontalRightSplitPane.getDividerLocation();
		locations[2] = verticalSplitPane.getDividerLocation();
		return locations;
	}

	/**
	 * Refresh, if a player is changed in the lineup
	 */
	public final void refresh() {
		playerOverviewTable.refresh();
		playerDetailsPanel.refresh();
	}

    public PlayerOverviewTableModel getTableModel() { return (PlayerOverviewTableModel)playerOverviewTable.getModel(); }

	/**
	 * Updates all the columns affected by a comparison.
	 */
	public final void refreshHRFComparison() {
		var playerTableModel = getTableModel();
		playerTableModel.reInitData();
        playerDetailsPanel.refresh();
    }

	/**
	 * Refreshes the table here and in the lineup panel when the groups / info has been changed
	 */
	public final void update() {
		refresh();
		Objects.requireNonNull(HOMainFrame.instance().getLineupPanel()).refresh();
	}

	// ----------init-----------------------------------------------
	private void initComponents() {
		setLayout(new BorderLayout());

        var panel = createComparisonPlayerSelectionPanel();
        var scrollPane = createTeamSummaryPanel(playerOverviewTableModel, comparisonPlayerSelectionPanel);
        Component table = createPlayerOverviewTable(scrollPane);
		horizontalRightSplitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, false);
        horizontalRightSplitPane.setRightComponent(panel);
		horizontalRightSplitPane.setLeftComponent(createPlayerDetailsPanel());

		verticalSplitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, false);
		verticalSplitPane.setLeftComponent(table);
		verticalSplitPane.setRightComponent(horizontalRightSplitPane);

		horizontalRightSplitPane.setDividerLocation(UserParameter.instance().spielerUebersichtsPanel_horizontalRightSplitPane);
		verticalSplitPane.setDividerLocation(UserParameter.instance().spielerUebersichtsPanel_verticalSplitPane);
		add(verticalSplitPane, BorderLayout.CENTER);
	}

	/*
	 * Initialize the players details
	 */
	private Component createPlayerDetailsPanel() {
		JTabbedPane tabbedPane = new JTabbedPane();
		playerDetailsPanel = new PlayerDetailsPanel(this);

		JScrollPane scrollPane = new JScrollPane(playerDetailsPanel);
		scrollPane.getVerticalScrollBar().setBlockIncrement(100);
		scrollPane.getVerticalScrollBar().setUnitIncrement(20);
		tabbedPane.addTab(TranslationFacility.tr("SpielerDetails"), scrollPane);

		spielerTrainingsSimulatorPanel = new SpielerTrainingsSimulatorPanel();
		scrollPane = new JScrollPane(spielerTrainingsSimulatorPanel);
		scrollPane.getVerticalScrollBar().setBlockIncrement(100);
		scrollPane.getVerticalScrollBar().setUnitIncrement(20);
		tabbedPane.addTab(TranslationFacility.tr("Skilltester"), scrollPane);

		return tabbedPane;
	}

	/*
	 * Initialize the players history
	 */
	private Component createComparisonPlayerSelectionPanel() {
		JPanel panel = new ImagePanel();
		panel.setLayout(new BorderLayout());
		comparisonPlayerSelectionPanel = new ComparisonPlayerSelectionPanel(this);

		final JScrollPane scrollPane = new JScrollPane(comparisonPlayerSelectionPanel);
		scrollPane.getVerticalScrollBar().setBlockIncrement(100);
		scrollPane.getVerticalScrollBar().setUnitIncrement(20);
		panel.add(comparisonPlayerSelectionPanel, BorderLayout.CENTER);
		panel.add(new JScrollPane(new RemoveGruppenPanel()), BorderLayout.NORTH);

        this.playerOverviewTableModel.setComparisonPlayerSelectionPanel(comparisonPlayerSelectionPanel);
		return panel;
	}

	/*
	 * Initialize the players tables
	 */
	private Component createPlayerOverviewTable(Component scrollPane) {
        JPanel overviewPanel = new JPanel();
        overviewPanel.setLayout(new BorderLayout());

        // table with the player's details
        playerOverviewTable = new PlayersTable(playerOverviewTableModel, 1);
        overviewPanel.add(playerOverviewTable.getContainerComponent(), BorderLayout.CENTER);
        overviewPanel.add(scrollPane, BorderLayout.SOUTH);

        return overviewPanel;
    }

    private Component createTeamSummaryPanel(PlayerOverviewTableModel playerOverviewTableModel, ComparisonPlayerSelectionPanel comparisonPlayerSelectionPanel) {
        TeamSummaryModel teamSummaryModel = new TeamSummaryModel();
        teamSummaryPanel = new TeamSummaryPanel(teamSummaryModel, playerOverviewTableModel, comparisonPlayerSelectionPanel);
        comparisonPlayerSelectionPanel.addChangeListener(teamSummaryPanel);
        var scrollPane = new JScrollPane(teamSummaryPanel,
            JScrollPane.VERTICAL_SCROLLBAR_NEVER,
            JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setPreferredSize(new Dimension((int) teamSummaryPanel.getPreferredSize().getWidth(),
            (int) teamSummaryPanel.getPreferredSize().getHeight() + 22));
        return scrollPane;
    }

    public void storeUserSettings() {
		var playerOverviewTableModel = (PlayerOverviewTableModel) playerOverviewTable.getModel();
		playerOverviewTableModel.storeUserSettings();
	}

	@Override
	public void reInit() {
		refresh();
	}

    public Player getSelectedPlayer() {
        if (this.playerOverviewTableModel != null) {
            return this.playerOverviewTableModel.getSelectedPlayer();
        }
        return null;
    }

    public ComparisonPlayerSelectionPanel getComparisonPlayerSelectionPanel() {
        return this.comparisonPlayerSelectionPanel;
    }
}
