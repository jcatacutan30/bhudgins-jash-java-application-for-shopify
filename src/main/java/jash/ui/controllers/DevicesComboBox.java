package jash.ui.controllers;

import java.awt.Container;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JComboBox;

import hudgins.bobby.UI.GBC;
import hudgins.bobby.logging.JLog;
import jash.model.Device;
import jash.model.Product;
import jash.ui.MainUI;

public class DevicesComboBox extends JComboBox<Device> implements ActionListener {
	
	/**
	 * 
	 */
	private static final long serialVersionUID = -1019543115125857668L;

	public DevicesComboBox(Container parent) {
		
		super();
		
		setPrototypeDisplayValue(new Device(0, "BOB", "Bobby Hudgins"));
		
		@SuppressWarnings("unchecked")
		JComboBox<Product> products = (JComboBox<Product>) MainUI.getJComp("productComboBox");
		products.addActionListener(this);
		
		MainUI.addJComp(parent, this, "devicesComboBox", new GBC(0, 1));
		
		actionPerformed(new ActionEvent(this, ActionEvent.ACTION_FIRST, "Empty"));
	}
	
	@Override
	public void actionPerformed(ActionEvent e) {

		@SuppressWarnings("unchecked")
		JComboBox<Product> products = (JComboBox<Product>) MainUI.getJComp("productComboBox");
		products.setEnabled(false);
		setEnabled(false);
		
		Product product = (Product) products.getSelectedItem();

		removeAllItems();
		List<Device> devices = new ArrayList<Device>();
		devices.add(Device.getForAll());
		devices.add(Device.getBatchOne());
		devices.add(Device.getBatchTwo());
		devices.add(Device.getBatchTwoTablets());
		devices.add(Device.getBatchThree());
		devices.add(Device.getBatchFour());
		devices.addAll(Device.getByProductId(product.getId()));
		
		if (devices.size() == 1)
			JLog.error("Selected product has no device");
		
		else {
			
			for (Device device : devices) {
				addItem(device);
			}
			
			products.requestFocus();
			setSelectedIndex(0);
		}
		
		products.setEnabled(true);
		setEnabled(true);
	}

}
