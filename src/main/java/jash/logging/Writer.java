package jash.logging;

import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.io.UnsupportedEncodingException;
import java.util.List;

import hudgins.bobby.logging.IJLog;
import jash.helpers.JashException;

public class Writer implements IJLog{
	
	private PrintWriter writer;
	private PrintWriter logWriter;
	
	public Writer (String logsName) throws JashException {

		try {
			logWriter = new PrintWriter(logsName + "_log.csv", "CP1252");
			writer = new PrintWriter(logsName + ".csv", "CP1252");
		} catch (FileNotFoundException | UnsupportedEncodingException e) {
			
			throw new JashException("Unable to create log files", e);
		}
	}
	
	public void close () {
		
		writer.close();
		logWriter.close();
	}

	public void log (String log) {
		logWriter.println(log);
		logWriter.flush();
	}
	
	public void writeRecord (List<String> record) {
		writer.println(String.join(",", cleanRecord(record)));
		writer.flush();
	}
	
	private static List<String> cleanRecord (List<String> record) {
		
		for (int ctr = 0; ctr < record.size(); ctr++) {

			String value = record.get(ctr);
			boolean withQuotes = false;
			
			if (value.contains("\"")) {
				value = value.replace("\"", "\"\"");
				withQuotes = true;
			}
			
			if (value.contains(","))
				withQuotes = true;
			
			if (withQuotes) {
				value = "\"" + value + "\"";
			}
			
			record.set(ctr, value);
		}
		
		return record;
	}

	@Override
	public void receiveLog(String log) {
		log(log);		
	}
}
