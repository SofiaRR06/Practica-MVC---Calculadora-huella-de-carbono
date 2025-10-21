package servlets;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.HuellaCarbonoService;

@WebServlet("/huella")
public class huellaControler extends HttpServlet {
	private static final long serialVersionUID = 1L;
	

    private final HuellaCarbonoService calcular = new HuellaCarbonoService();
    
    /**
     * @see HttpServlet#HttpServlet()
     */
    public huellaControler() {
        super();
        // TODO Auto-generated constructor stub
    }
    
    /*Recoge los párametros de la URL y los copia a los atributos, después muestra el JSP*/
    protected void doGet(HttpServletRequest request, jakarta.servlet.http.HttpServletResponse response) throws ServletException, IOException {
        copiarParametros(request, "error");
        copiarParametros(request, "op");
        copiarParametros(request, "kg");
        copiarParametros(request, "impacto");
        copiarParametros(request, "comp");

        request.getRequestDispatcher("/WEB-INF/views/huella.jsp").forward(request, response);
    }
    
    /*Método auxiliar que recoge un párametro, verifica que no sea nulo y lo pasa como atributo al JSP*/
    private void copiarParametros(HttpServletRequest request, String parametroACopiar) {
        String valorParametroCopiado = request.getParameter(parametroACopiar);
        if (valorParametroCopiado != null && !valorParametroCopiado.isBlank()) {
            request.setAttribute(parametroACopiar, valorParametroCopiado);
        }
    }
    
    //Recibe los datos, valida los datos, calcula resultados y no muestra nada solo redirecciona al get
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        /*Obtener parámetros y limpiar espacios*/
        String transporte = safeTrim(request.getParameter("transporte"));
        String kmDiariosStr = safeTrim(request.getParameter("km"));
        String diasStr = safeTrim(request.getParameter("dias"));
        String operacion = safeTrim(request.getParameter("op"));
        
        //Asegura que el servlet se llame relativo a mi app para evitar el error 404 (path) 
        String context = request.getContextPath();
        
        //Validar que el transporte sea válido
        if (transporte == null || !isTransporteValido(transporte)) {
            redirectWithError(response, context, "transporte_invalido");
            return;
        }

        //Validar kmDiarios copiando los datos del String en una variable nueva
        double kmDiarios;
        try {
            if (kmDiariosStr == null || kmDiariosStr.isBlank()) throw new NumberFormatException();
            kmDiariosStr = kmDiariosStr.replace(',', '.');
            kmDiarios = Double.parseDouble(kmDiariosStr);
            if (kmDiarios <= 0) {
                redirectWithError(response, context, "km_debe_ser_mayor_que_0");
                return;
            }
        } catch (NumberFormatException e) {
            redirectWithError(response, context, "km_invalido");
            return;
        }

        //Validar días copiando los datos del String en una variable nueva
        int dias;
        try {
            if (diasStr == null || diasStr.isBlank()) throw new NumberFormatException();
            dias = Integer.parseInt(diasStr);
            if (dias < 1 || dias > 7) {
                redirectWithError(response, context, "dias_debe_entre_1_y_7");
                return;
            }
        } catch (NumberFormatException e) {
            redirectWithError(response, context, "dias_invalido");
            return;
        }

        //Validar operación
        if (operacion == null || !isOperacionValida(operacion)) {
            redirectWithError(response, context, "operacion_invalida");
            return;
        }

        //Si la operación es correcta calcula los kg huella semanal
        double kgSem = calcular.calcularSemanal(transporte, kmDiarios, dias);

        //Construir URL de redirección pasando los resultados como parámetros. Para calcular el impacto no hacen falta más parámetros
        String redirectUrl = context + "/huella?op=" + URLEncoder.encode(operacion, StandardCharsets.UTF_8);
        redirectUrl += "&kg=" + URLEncoder.encode(Double.toString(kgSem), StandardCharsets.UTF_8);
        
        //Dependiendo de la operación se añaden los parámetros necesarios a la URL
        switch (operacion) {
            case "CLASIFICAR_IMPACTO":
                String impacto = calcular.clasificarImpacto(kgSem);
                redirectUrl += "&impacto=" + URLEncoder.encode(impacto, StandardCharsets.UTF_8);
                break;
            case "PROPONER_COMPENSACION":
                String comp = calcular.proponerCompensacion(kgSem);
                redirectUrl += "&comp=" + URLEncoder.encode(comp, StandardCharsets.UTF_8);
                break;
        }

        //Redirigir al get para copiar los párametros y mostrarlos
        response.sendRedirect(redirectUrl);
    }
    
    //Función que redirige a /huella indicando en la URL que ha habido un error 
    private void redirectWithError(jakarta.servlet.http.HttpServletResponse response, String contextPath, String errorKey) throws IOException {
        String error = URLEncoder.encode(errorKey, StandardCharsets.UTF_8);
        response.sendRedirect(contextPath + "/huella?error=" + error);
    }
    
    //Funciones auxiliares para las validaciones
    private boolean isTransporteValido(String t) {
        if (t == null) return false;
        switch (t.toUpperCase()) {
            case "COCHE":
            case "AUTOBUS":
            case "TREN":
            case "BICI":
            case "PIE":
                return true;
            default:
                return false;
        }
    }

    private boolean isOperacionValida(String op) {
        if (op == null) return false;
        switch (op) {
            case "CALC_SEMANAL":
            case "CLASIFICAR_IMPACTO":
            case "PROPONER_COMPENSACION":
                return true;
            default:
                return false;
        }
    }
    
    //Si la cadena está vacia devuelve null para no romper el programa
    private String safeTrim(String cadena) {
    	if (cadena == null) {
    	    return null;
    	} else {
    	    return cadena.trim();
    }
}
}

