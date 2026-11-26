package modelo;
import java.math.BigDecimal;
import java.math.RoundingMode;
public interface ConMinibar {
    default BigDecimal calcularMinibar(BigDecimal consumo){
        return consumo.multiply(new BigDecimal("1.19")).setScale(2,RoundingMode.HALF_UP);
    }
}
