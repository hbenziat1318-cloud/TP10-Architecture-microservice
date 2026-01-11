package ma.projet.restclient.entities;

import org.simpleframework.xml.ElementList;
import org.simpleframework.xml.Root;

import java.util.List;

@Root(name = "List", strict = false)
public class CompteXmlList {

    @ElementList(entry = "item", inline = true, required = false)
    private List<Compte> items;

    public List<Compte> getItems() { return items; }
    public void setItems(List<Compte> items) { this.items = items; }
}
