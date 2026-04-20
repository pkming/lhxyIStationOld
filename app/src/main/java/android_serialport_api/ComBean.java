package android_serialport_api;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ComBean {
	public byte[] bRec = null;
	public String sComPort = "";
	public String sRecTime = "";

	public ComBean(String paramString, byte[] paramArrayOfByte, int paramInt) {
		this.sComPort = paramString;
		this.bRec = new byte[paramInt];
		for (int i = 0;; ++i) {
			if (i >= paramInt) {
				this.sRecTime = new SimpleDateFormat("hh:mm:ss", Locale.US)
						.format(new Date());
				return;
			}
			this.bRec[i] = paramArrayOfByte[i];
		}
	}
}