package model;

public class HuellaCarbonoService {
	
	private static final double HUELLA_COCHE = 0.21;
	private static final double HUELLA_AUTOBUS = 0.10;
	private static final double HUELLA_TREN = 0.04;
	private static final double HUELLA_BICI = 0.00;
	private static final double HUELLA_PIE = 0.00;
	private static final double CO2_ARBOL_POR_SEMANA = 0.4;
	
	public double calcularSemanal(String transporte, double kmDiarios, int diasSemanales) {
		double kgCarbono = 0;
		
		switch (transporte) {
	    case "COCHE":
	        kgCarbono = HUELLA_COCHE * kmDiarios * diasSemanales;
	        break;

	    case "AUTOBUS":
	        kgCarbono = HUELLA_AUTOBUS * kmDiarios * diasSemanales;
	        break;

	    case "TREN":
	        kgCarbono = HUELLA_TREN * kmDiarios * diasSemanales;
	        break;
	        
	    case "BICI":
	        kgCarbono = HUELLA_BICI * kmDiarios * diasSemanales;
	        break;

	    case "PIE":
	        kgCarbono = HUELLA_PIE * kmDiarios * diasSemanales;
	        break;
		}
		return kgCarbono;
	}
	
	public String clasificarImpacto(double kgSem) {
		String impacto = " ";
		
		if(kgSem <= 5) {
			impacto = "Bajo";
		}
		
		else if(kgSem <= 15) {
			impacto = "Media";
		}
		
		else if(kgSem > 15) {
			impacto = "Alto";
		}
		
		return impacto;
	}

	public String proponerCompensacion(double kgSem) {
		String propuesta = " ";
		
		long arbolesAPlantar = Math.max(1, Math.round(kgSem / CO2_ARBOL_POR_SEMANA));
		
		double kmBici = kgSem / HUELLA_COCHE; // km en bici equivalentes para compensar kgSem
		
		propuesta = "Para compensar " +kgSem + " kg hay que plantar " +arbolesAPlantar +" (equivalente anual) o hacer " +kmBici +" km en bici si sustituyes el coche esta semana";

		return propuesta;
	}
}
