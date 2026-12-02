import { useState, useEffect } from 'react';

import Form from 'react-bootstrap/Form';

import PlayerSelect from '../player-select';

export default function SocialRead({ players, onChange }) {
    const [player, setPlayer] = useState("1");
    const [trust, setTrust] = useState(false);

    useEffect(() => {
        onChange({player: "1", trust: false, summary: `You do not trust ${players[1]}`});
    }, []);

    function handlePlayerChange(e) {
        setPlayer(e.target.value);
        onChange({player: e.target.value, trust, summary: `You ${trust ? "trust" : "do not trust"} ${players[e.target.value]}`});
    }

    function handleTrustChange(e) {
        setTrust(e.target.checked);
        onChange({player, trust: e.target.checked, summary: `You ${e.target.checked ? "trust" : "do not trust"} ${players[player]}`});
    }
    
    return (
        <>
            <Form.Group>
                <Form.Label>Player</Form.Label>
                <PlayerSelect players={players} value={player} onChange={handlePlayerChange} />
            </Form.Group>
            <Form.Group>
                <Form.Label>Trustworthy?</Form.Label>
                <Form.Check checked={trust} onChange={handleTrustChange} />
            </Form.Group>
        </>
    )
}