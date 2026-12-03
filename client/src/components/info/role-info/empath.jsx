import { useState, useEffect } from 'react';

import Form from 'react-bootstrap/Form';

import PlayerSelect from '../../player-select';

export default function Empath({ players, onChange }) {
    const [player1, setPlayer1] = useState("1");
    const [player2, setPlayer2] = useState("2");
    const [neighbors, setNeighbors] = useState("0");

    useEffect(() => {
        onChange({ info: { player1: "1", player2: "2", neighbors: "0" }, summary: "0 neighbors are evil (Empath)" });
    }, []);

    function handlePlayer1Change(e) {
        setPlayer1(e.target.value);
        onChange({ info: { player1: e.target.value, player2, neighbors }, summary: `${neighbors} neighbors are evil (Empath)` });
    }

    function handlePlayer2Change(e) {
        setPlayer2(e.target.value);
        onChange({ info: { player1, player2: e.target.value, neighbors }, summary: `${neighbors} neighbors are evil (Empath)` });
    }

    function handleNeighborsChange(e) {
        setNeighbors(e.target.value);
        onChange({ info: { player1, player2, neighbors: e.target.value }, summary: `${e.target.value} neighbors are evil (Empath)` });
    }
    
    return (
        <>
        <Form.Group>
            <Form.Label>Player 1</Form.Label>
            <PlayerSelect players={players} value={player1} onChange={handlePlayer1Change} />
        </Form.Group>
        <Form.Group>
            <Form.Label>Player 2</Form.Label>
            <PlayerSelect players={players} value={player2} onChange={handlePlayer2Change} />
        </Form.Group>
        <Form.Group>
            <Form.Label>Evil Neighbors</Form.Label>
            <Form.Select value={neighbors} onChange={handleNeighborsChange}>
                <option value={0}>0</option>
                <option value={1}>1</option>
                <option value={2}>2</option>
            </Form.Select>
        </Form.Group>
        </>
    )
}