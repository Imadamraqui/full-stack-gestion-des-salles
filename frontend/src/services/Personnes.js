import asios from 'axios'
const Personne_API_URL = 'http://localhost:8000/api/personnes'

class PersonnesService {
    getPersonnes() {
        return axios.get(Personne_API_URL)
    }
   
    
}
export default new PersonnesService()