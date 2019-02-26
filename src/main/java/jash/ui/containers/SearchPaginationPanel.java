package jash.ui.containers;

import java.awt.BorderLayout;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.GridBagLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

import hudgins.bobby.UI.GBC;
import jash.logic.Search;
import jash.ui.MainUI;
import jash.ui.controllers.SearchDeleteButton;
import jash.ui.controllers.SearchNextButton;
import jash.ui.controllers.SearchPreviousButton;
import jash.ui.controllers.SearchReviseButton;

public class SearchPaginationPanel extends JPanel {

	private static final long serialVersionUID = 5210887593982458401L;

	public SearchPaginationPanel (Container parent) {
		
		setLayout(new GridBagLayout());
		setBorder(new EmptyBorder(3, 3, 0, 3));
		
		paginationStatus();
		
		new SearchPreviousButton(this);
		new SearchNextButton(this);
		new SearchDeleteButton(this);
		new SearchReviseButton(this);
		
		MainUI.addJComp(parent, this, "searchPaginationPanel", BorderLayout.SOUTH);
	}
	
	private void paginationStatus() {
		
		JLabel lbl = new JLabel("Page ");
		GBC gbc = new GBC();
		MainUI.addJComp(this, lbl, "_pageLabel", gbc);
		
		JTextField jtf = new JTextField("1");
		jtf.addActionListener(pageTextListener());
		jtf.setEnabled(false);
		gbc = new GBC(2, 0);
		gbc.insets.right = 0;
		gbc.insets.left = 0;
		MainUI.addJComp(this, jtf, "searchPageTextField", gbc);
		
		Dimension sze = new Dimension(30, jtf.getHeight());
		jtf.setMinimumSize(sze);
		jtf.setSize(sze);
		jtf.setPreferredSize(sze);
		jtf.setHorizontalAlignment(SwingConstants.CENTER);
		
		JLabel totalPg = new JLabel ("of 1");
		gbc = new GBC(4, 0);
		MainUI.addJComp(this, totalPg, "searchTotalPageLabel", gbc);
		
	}
	
	private ActionListener pageTextListener() {
		return new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent e) {
				
				JTextField jtf = ((JTextField) e.getSource());
				int max = Search.getTotalPages();
				
				int pg;
				try {
					pg = Integer.parseInt(jtf.getText());
				} catch (NumberFormatException exc) {
					pg = 1;
				}
				
				if (pg < 1) {
					jtf.setText("1");
					pg = 1;
				}
				else if (pg > max) {
					jtf.setText(Integer.toString(max));
					pg = max;
				}
				
				Search.setPage(pg);
			}
			
		};
	}
}
