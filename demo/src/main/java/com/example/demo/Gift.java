package com.example.demo;
import jakarta.persistence.*;

@Entity
@Table(name = "gifts")
public class Gift {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	private String name;
	private Double price;
	private boolean purchased;

	public Gift(){}

	public Gift(String name, Double price, boolean purchased){
		this.name = name;
		this.price = price;
		this.purchased = purchased;
	}

	public Long getId(){ return id; }
	public String getName(){ return name; }
	public void setName(String name){ this.name = name; }
	public Double getPrice(){ return price; }
	public void setPrice(Double price){ this.price = price; }
	public boolean isPurchased(){ return purchased; }
	public void setPurchased(boolean purchased){ this.purchased = purchased; }

	public String getGreeting(){
		return "Hello from Gift!";
	}
}
