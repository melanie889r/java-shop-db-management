package es.fempa.acd.entities;

import jakarta.persistence.*;

import java.io.Serializable;
import java.util.Date;

@Entity
@Table(name = "shipments")
public class Shipments implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @Column(name = "shipment_id", nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer shipmentId;

    @Column(name = "order_id", nullable = false)
    private Integer orderId;

    @Column(name = "carrier", nullable = false)
    private String carrier;

    @Column(name = "tracking_no", nullable = false)
    private String trackingNo;

    @Column(name = "shipped_at", nullable = false)
    private Date shippedAt;

    @Column(name = "status", nullable = false)
    private String status;

    public void setShipmentId(Integer shipmentId) {
        this.shipmentId = shipmentId;
    }

    public Integer getShipmentId() {
        return shipmentId;
    }

    public void setOrderId(Integer orderId) {
        this.orderId = orderId;
    }

    public Integer getOrderId() {
        return orderId;
    }

    public void setCarrier(String carrier) {
        this.carrier = carrier;
    }

    public String getCarrier() {
        return carrier;
    }

    public void setTrackingNo(String trackingNo) {
        this.trackingNo = trackingNo;
    }

    public String getTrackingNo() {
        return trackingNo;
    }

    public void setShippedAt(Date shippedAt) {
        this.shippedAt = shippedAt;
    }

    public Date getShippedAt() {
        return shippedAt;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getStatus() {
        return status;
    }

    @Override
    public String toString() {
        return "Shipments{" +
                "shipmentId=" + shipmentId + '\'' +
                "orderId=" + orderId + '\'' +
                "carrier=" + carrier + '\'' +
                "trackingNo=" + trackingNo + '\'' +
                "shippedAt=" + shippedAt + '\'' +
                "status=" + status + '\'' +
                '}';
    }
}
