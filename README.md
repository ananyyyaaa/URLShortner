I have built the project using Base62.
I have also tried to implement custom aliases(i.e. we can make our own short code) and i have also added configurable expiry of 7 days.
H2 in-memory database is here by keeping in mind that this should be cloud agnostic. 

APIs here are 
POST - /api/short(this is for auto short code)
POST - /api/short/custom (this is for customized short code)
GET/{shortCode) - which redirects us to long URL

the server is working on - http://localhost:8080

THANKYOU!!
