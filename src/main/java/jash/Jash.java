package jash;

import java.io.IOException;

import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;

import org.apache.commons.lang3.SystemUtils;

import jash.api.Throttle;
import jash.logging.JLog;
import jash.logging.Writer;
import jash.ui.MainUI;

public class Jash extends Helper {
	
	public static void main(String[] args) {
		
		try {
			
			Writer writer = new Writer("Program log");
			JLog.addListener(writer);
			
		} catch (JashException e) {
			
			System.out.println(e.getMessage());
			e.printStackTrace();
			System.exit(1);
		}
		
		try {

			loadProperties();
			
			if (!SystemUtils.IS_OS_MAC) {
				UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
			}			
			
		} catch (ClassNotFoundException | InstantiationException | IllegalAccessException
				| UnsupportedLookAndFeelException e) {
			
			JLog.error("Unable to set UI look and feel");
			
		} catch (IOException e) {
			
			exit(e);
		}
		
		Throttle.throttle();
		
		MainUI ui = new MainUI();
		ui.setVisible(true);;
	}
}
