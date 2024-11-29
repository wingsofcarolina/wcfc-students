package org.wingsofcarolina.students.resources;

public class Statistics {
	private Integer count = 0;
	private Integer soloCount = 0;
	private Double soloHours = 0.0;
	private Integer certificateCount = 0;
	private Double certificateHours = 0.0;
	
	public Integer getCount() {
		return count;
	}
	
	public void setCount(Integer count) {
		this.count = count;
	}
	
	public Integer getSolo() {
		return soloCount;
	}

	public void setSolo(Integer solo) {
		this.soloCount = solo;
	}

	public Double getSoloHours() {
		return soloHours;
	}

	public void setSoloHours(Double soloHours) {
		this.soloHours = soloHours;
	}

	public Integer getCertificate() {
		return certificateCount;
	}

	public void setCertificate(Integer certificate) {
		this.certificateCount = certificate;
	}

	public Double getCertificateHours() {
		return certificateHours;
	}

	public void setCertificateHours(Double certificateHours) {
		this.certificateHours = certificateHours;
	}

	public Double getSoloAverage() {
		if (soloCount > 0) {
			return soloHours / soloCount;
		} else {
			return 0.0;
		}
	}
	
	public Double getCertificateAverage() {
		if (certificateCount > 0) {
			return certificateHours / certificateCount;
		} else {
			return 0.0;
		}
	}
	public void incrementSolo() {
		System.out.println("Incrementing the solo count : " + soloCount);
		soloCount++;
	}

	public void updateSoloTotal(Double soloHours) {
		this.soloHours += soloHours;
	}

	public void incrementCertificate() {
		System.out.println("Incrementing the certificate count : " + certificateCount);
		certificateCount++;
	}

	public void updateCertificateTotal(Double certificatedHours) {
		this.certificateHours += certificatedHours;
	}

	
}
