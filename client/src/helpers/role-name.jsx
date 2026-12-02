const roleNames = new Map([
    ["washerwoman", "Washerwoman"],
    ["librarian", "Librarian"],
    ["investigator", "Investigator"],
    ["chef", "Chef"],
    ["empath", "Empath"],
    ["fortune-teller", "Fortune Teller"],
    ["undertaker", "Undertaker"],
    ["monk", "Monk"],
    ["ravenkeeper", "Ravenkeeper"],
    ["virgin", "Virgin"],
    ["slayer", "Slayer"],
    ["soldier", "Soldier"],
    ["mayor", "Mayor"],
    ["butler", "Butler"],
    ["drunk", "Drunk"],
    ["saint", "Saint"],
    ["recluse", "Recluse"],
    ["baron", "Baron"],
    ["scarlet-woman", "Scarlet Woman"],
    ["poisoner", "Poisoner"],
    ["spy", "Spy"],
    ["imp", "Imp"]
]);

export default function getRoleName(input) {
    return roleNames.get(input) ?? input;
}