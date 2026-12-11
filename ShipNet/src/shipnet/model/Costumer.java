package shipnet.model;

public class Costumer implements Comparable<Costumer> {
	private int id;
	private String name;
	private String phone;
	private Address address;
	
	 public Costumer(int id, String name, String phone, Address address) {
	        setId(id);
	        setName(name);
	        setPhone(phone);
	        setAddress(address);
	    } 
	
	 public void setId(int id) {
		 if (id <= 0){
			 throw new IllegalArgumentException("Costumer ID must be positive.");
		 }
		 this.id = id;
	 }
	 
	 public void setName(String name) {
		 if (name == null || name.trim().isEmpty()) {
			 throw new IllegalArgumentException("Name can not be empty.");
		 }
		 this.name = name;
	 }
	
	 public void setAddress(Address address) {
		 if(address == null) {
			 throw new IllegalArgumentException("Custumer address cant be null");
		 }
		 this.address = address;
	 }
	
	 public void setPhone(String phone) {
	        if (phone == null || !phone.matches("\\+?[0-9]{8,15}")) {
	            throw new IllegalArgumentException(
	                "Phone number must contain 8-15 digits (optionally starting with +).");
	        }
	        this.phone = phone;
	    }
	 
	 
	 public int getId() {
		 return id;
	 }
	 public String getName() {
		 return name;
	 }
	 public String getPhone() {
		 return phone;
	 }
	 public Address getAddress() {
		 return address;
	 }
	 
	 @Override
	 public int compareTo(Costumer other) {
		 return this.name.compareToIgnoreCase(other.name);
	 }
	 @Override
	 public boolean equals(Object obj) {
		 if(this == obj) return true;
		 if (!(obj instanceof Costumer)) return false;
	        Costumer other = (Costumer) obj;
	        return this.id == other.id;
	 }
	 @Override
	 public int hashCode() {
		 return Integer.hashCode(id);
	 }
	 @Override
	    public String toString() {
	        return "Customer #" + id + " | " + name + " | " + phone + " | " + address;
	    }
}

