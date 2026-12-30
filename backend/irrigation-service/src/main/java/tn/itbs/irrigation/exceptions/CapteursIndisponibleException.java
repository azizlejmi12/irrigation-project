package tn.itbs.irrigation.exceptions;

public class CapteursIndisponibleException extends RuntimeException {

	public CapteursIndisponibleException(Throwable cause) {
		super("Service capteurs-service indisponible", cause);
	}
}