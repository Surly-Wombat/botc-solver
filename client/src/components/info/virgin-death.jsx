import { useState, useEffect } from 'react';

import Form from 'react-bootstrap/Form';

import PlayerSelect from '../player-select';

export default function VirginDeath({ players, onChange }) {
    const [virgin, setVirgin] = useState("0");
    const [nominator, setNominator] = useState("1");

    useEffect(() => {
        onChange({ virgin: "0", nominator: "1", summary: `The Virgin (You) is nominated by ${players[1]}, who dies` });
    }, []);

    function handleVirginChange(e) {
        setVirgin(e.target.value);
        onChange({ virgin: e.target.value, nominator, summary: `The Virgin (${players[e.target.value]}) is nominated by ${players[nominator]}, who dies` });
    }

    function handleNominatorChange(e) {
        setNominator(e.target.value);
        onChange({ virgin, nominator: e.target.value, summary: `The Virgin (${players[virgin]}) is nominated by ${players[e.target.value]}, who dies` });
    }

    return (
        <>
            <Form.Group>
                <Form.Label>Virgin</Form.Label>
                <PlayerSelect players={players} value={virgin} onChange={handleVirginChange} />
            </Form.Group>
            <Form.Group>
                <Form.Label>Nominator</Form.Label>
                <PlayerSelect players={players} value={nominator} onChange={handleNominatorChange} />
            </Form.Group>
        </>
    )
}