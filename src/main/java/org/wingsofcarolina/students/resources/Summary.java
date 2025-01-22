package org.wingsofcarolina.students.resources;

import java.util.Date;

import com.fasterxml.jackson.annotation.JsonProperty;

public class Summary {
	private Date startDate = new Date();
	private Integer count = 0;
	private Integer withdrew = 0;
	private Double averageFlights = 0.0;
	private Integer minFlights = null;
	private Integer maxFlights = null;
	private Integer soloCount = 0;
	private Double soloHours = 0.0;
	private Double minSoloHours = null;
	private Double maxSoloHours = null;
	private Integer certificateCount = 0;
	private Double certificateHours = 0.0;
	private Double minCertificateHours = null;
	private Double maxCertificateHours = null;

	public Date getStartDate() {
		return startDate;
	}
	
	public void setStartDate(Date date) {
		startDate = date;
	}
	
	public Integer getCount() {
		return count;
	}
	
	public void setCount(Integer count) {
		this.count = count;
	}
	
	public Integer getWithdrewCount() {
		return withdrew;
	}

	public void setWithdrewCount(Integer inactive) {
		this.withdrew = inactive;
	}

	public Integer getSoloCount() {
		return soloCount;
	}

	public void setSoloCount(Integer solo) {
		this.soloCount = solo;
	}

	public Double getSoloHours() {
		return soloHours;
	}

	public void setSoloHours(Double soloHours) {
		this.soloHours = soloHours;
	}

	public Double getMinSoloHours() {
		return minSoloHours;
	}

	public void setMinSoloHours(Double minSoloHours) {
		this.minSoloHours = minSoloHours;
	}

	public Double getMaxSoloHours() {
		return maxSoloHours;
	}

	public void setMaxSoloHours(Double maxSoloHours) {
		this.maxSoloHours = maxSoloHours;
	}

	public void updateSoloMinMax(Double soloHours) {
		if (minSoloHours == null ) {
			this.minSoloHours = soloHours;
		} else if (minSoloHours > soloHours) {
			this.minSoloHours = soloHours;
		}
		if (maxSoloHours == null) {
			this.maxSoloHours = soloHours;
		} else if (maxSoloHours < soloHours) {
			this.maxSoloHours = soloHours;
		}
	}	
	
	@JsonProperty
	public Double getSoloAverage() {
		if (soloCount > 0) {
			return soloHours / soloCount;
		} else {
			return 0.0;
		}
	}

	public Integer getCertificateCount() {
		return certificateCount;
	}

	public void setCertificateCount(Integer certificate) {
		this.certificateCount = certificate;
	}

	public Double getCertificateHours() {
		return certificateHours;
	}

	public void setCertificateHours(Double certificateHours) {
		this.certificateHours = certificateHours;
	}

	public Double getMinCertificateHours() {
		return minCertificateHours;
	}

	public void setMinCertificateHours(Double minCertificateHours) {
		this.minCertificateHours = minCertificateHours;
	}

	public Double getMaxCertificateHours() {
		return maxCertificateHours;
	}

	public void setMaxCertificateHours(Double maxCertificateHours) {
		this.maxCertificateHours = maxCertificateHours;
	}
	
	public Double getAverageFlights() {
		return averageFlights;
	}

	public void setAverageFlights(Double averageFlights) {
		this.averageFlights = averageFlights;
	}

	public Integer getMinFlights() {
		return minFlights;
	}

	public void setMinFlights(Integer minFlights) {
		this.minFlights = minFlights;
	}

	public Integer getMaxFlights() {
		return maxFlights;
	}

	public void setMaxFlights(Integer maxFlights) {
		this.maxFlights = maxFlights;
	}

	public void updateFlightsMinMax(Integer flights) {
		if (minFlights == null) {
			minFlights = flights;
		} else if (flights < minFlights) {
			minFlights = flights;
		}
		if (maxFlights == null) {
			maxFlights = flights;
		} else if (flights > maxFlights) {
			maxFlights = flights;
		}
	}
	
	public void updateCertificateMinMax(Double certificateHours) {
		if (minCertificateHours == null ) {
			this.minCertificateHours = certificateHours;
		} else if (minCertificateHours > certificateHours) {
			this.minCertificateHours = certificateHours;
		}
		if (maxCertificateHours == null) {
			this.maxCertificateHours = certificateHours;
		} else if (maxCertificateHours < certificateHours) {
			this.maxCertificateHours = certificateHours;
		}
	}	
	
	@JsonProperty
	public Double getCertificateAverage() {
		if (certificateCount > 0) {
			return certificateHours / certificateCount;
		} else {
			return 0.0;
		}
	}
	public void incrementSolo() {
		soloCount++;
	}

	public void updateSoloTotal(Double soloHours) {
		this.soloHours += soloHours;
	}

	public void incrementCertificate() {
		certificateCount++;
	}

	public void updateCertificateTotal(Double certificatedHours) {
		this.certificateHours += certificatedHours;
	}

	public void incrementWithdrewCount() {
		this.withdrew++;
	}
}
