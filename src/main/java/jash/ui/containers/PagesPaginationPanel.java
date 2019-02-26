package jash.ui.containers;

import java.awt.BorderLayout;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Insets;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

import hudgins.bobby.UI.GBC;
import jash.ui.MainUI;
import jash.ui.controllers.PagesNextButton;
import jash.ui.controllers.PagesPreviousButton;
import jash.ui.controllers.PagesReviseButton;

public class PagesPaginationPanel extends JPanel {
	
	private static final long serialVersionUID = -4068562145146716475L;

	public PagesPaginationPanel(Container parent) {
		
		setLayout(GBC.layout());

		paginationStatus();
		new PagesPreviousButton(this);
		new PagesNextButton(this);
		
		new PagesReviseButton(this);
		
		MainUI.addJComp(parent, this, "pagesPaginationPanel", BorderLayout.SOUTH);
	}
	
	private void paginationStatus() {
		
		JLabel lbl = new JLabel("Page");
		GBC gbc = new GBC();
		gbc.insets.left = 10;
		MainUI.addJComp(this, lbl, "pagesPaginationLabel", gbc);
		
		JTextField txt = new JTextField("1");
		txt.setEnabled(false);

		Dimension sze = new Dimension(25, 25);
		txt.setMargin(new Insets(2, 2, 2, 2));
		txt.setPreferredSize(sze);
		txt.setHorizontalAlignment(SwingConstants.CENTER);
		
		gbc = new GBC(2, 0);
		gbc.insets.bottom = 2;
		gbc.insets.top = 5;
		
		MainUI.addJComp(this, txt, "pagesPaginationTextField", gbc);
	}

}
