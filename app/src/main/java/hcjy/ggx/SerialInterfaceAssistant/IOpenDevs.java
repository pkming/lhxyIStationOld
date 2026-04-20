package hcjy.ggx.SerialInterfaceAssistant;

public abstract interface IOpenDevs {
	public abstract void closePorts();

	public abstract int openPorts(String paramString, int paramInt);

	public abstract String readMes();

	public abstract int send(byte[] paramArrayOfByte);
}

/*
 * Location:
 * C:\Users\Administrator\Desktop\APK反编译工具及说明\APK反编译工具\jdgui\classes_dex2jar
 * .jar Qualified Name: hcjy.ggx.SerialInterfaceAssistant.IOpenDevs JD-Core
 * Version: 0.5.4
 */